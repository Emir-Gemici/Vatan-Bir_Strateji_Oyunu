package com.vatan.graphics;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL41;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.lwjgl.opengl.GL20.*;

/**
 * SHA-256 anahtarlı GLSL shader derleyici ve isteğe bağlı program ikili önbelleği.
 * {@code GL_ARB_get_program_binary} / OpenGL 4.1 desteklendiğinde diskten hızlı yükler;
 * bozuk önbellek veya uyumsuz sürücü durumunda sessizce kaynaktan yeniden derler.
 */
public final class ShaderProgramCache {
    private final Path cacheDir;
    private final Map<String, Integer> memoryPrograms = new ConcurrentHashMap<>();
    private int cacheHits = 0;

    public ShaderProgramCache() {
        this(Paths.get(System.getProperty("user.home"), ".vatan", "shader-cache"));
    }

    public ShaderProgramCache(Path cacheDir) {
        this.cacheDir = cacheDir;
    }

    public int getCacheHits() {
        return cacheHits;
    }

    public static String hashSources(String name, String vertexSrc, String fragmentSrc, String rendererHint) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update((name == null ? "" : name).getBytes(StandardCharsets.UTF_8));
            md.update((byte) 0);
            md.update((rendererHint == null ? "" : rendererHint).getBytes(StandardCharsets.UTF_8));
            md.update((byte) 0);
            md.update((vertexSrc == null ? "" : vertexSrc).getBytes(StandardCharsets.UTF_8));
            md.update((byte) 0);
            md.update((fragmentSrc == null ? "" : fragmentSrc).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(md.digest()).substring(0, 20);
        } catch (Exception e) {
            throw new IllegalStateException("Shader SHA-256 üretilemedi", e);
        }
    }

    public int getOrCompile(String name, String vertexSrc, String fragmentSrc,
                            String rendererHint, GpuResourceRegistry registry) {
        String key = hashSources(name, vertexSrc, fragmentSrc, rendererHint);
        Integer existing = memoryPrograms.get(key);
        if (existing != null) {
            cacheHits++;
            return existing;
        }

        boolean supportsBinary = false;
        try {
            supportsBinary = GL.getCapabilities().GL_ARB_get_program_binary || GL.getCapabilities().OpenGL41;
        } catch (Throwable ignored) { }

        if (supportsBinary) {
            Integer loaded = tryLoadBinary(key);
            if (loaded != null && loaded > 0) {
                cacheHits++;
                registry.trackProgram(loaded);
                memoryPrograms.put(key, loaded);
                return loaded;
            }
        }

        int vs = compileShader(name + ".vert", GL_VERTEX_SHADER, vertexSrc);
        int fs = compileShader(name + ".frag", GL_FRAGMENT_SHADER, fragmentSrc);
        int program = glCreateProgram();
        glAttachShader(program, vs);
        glAttachShader(program, fs);
        if (supportsBinary) {
            try { GL41.glProgramParameteri(program, GL41.GL_PROGRAM_BINARY_RETRIEVABLE_HINT, GL_TRUE); } catch (Throwable ignored) { }
        }
        glLinkProgram(program);
        glDeleteShader(vs);
        glDeleteShader(fs);
        if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
            String log = glGetProgramInfoLog(program);
            glDeleteProgram(program);
            throw new IllegalStateException("Shader bağlantı hatası (" + name + "): " + log);
        }
        if (supportsBinary) {
            trySaveBinary(key, program);
        }
        registry.trackProgram(program);
        memoryPrograms.put(key, program);
        return program;
    }

    public void clearMemoryMap() {
        memoryPrograms.clear();
        cacheHits = 0;
    }

    private Integer tryLoadBinary(String key) {
        try {
            Path binPath = cacheDir.resolve(key + ".bin");
            Path fmtPath = cacheDir.resolve(key + ".fmt");
            if (!Files.exists(binPath) || !Files.exists(fmtPath)) return null;
            int format = Integer.parseInt(Files.readString(fmtPath, StandardCharsets.UTF_8).trim());
            byte[] bytes = Files.readAllBytes(binPath);
            if (bytes.length == 0 || bytes.length > 8 * 1024 * 1024) return null;
            ByteBuffer bb = org.lwjgl.BufferUtils.createByteBuffer(bytes.length);
            bb.put(bytes).flip();
            int prog = glCreateProgram();
            GL41.glProgramBinary(prog, format, bb);
            if (glGetProgrami(prog, GL_LINK_STATUS) == GL_TRUE) {
                return prog;
            }
            glDeleteProgram(prog);
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void trySaveBinary(String key, int program) {
        try {
            int len = glGetProgrami(program, GL41.GL_PROGRAM_BINARY_LENGTH);
            if (len <= 0 || len > 8 * 1024 * 1024) return;
            Files.createDirectories(cacheDir);
            ByteBuffer buf = org.lwjgl.BufferUtils.createByteBuffer(len);
            IntBuffer realLen = org.lwjgl.BufferUtils.createIntBuffer(1);
            IntBuffer fmt = org.lwjgl.BufferUtils.createIntBuffer(1);
            GL41.glGetProgramBinary(program, realLen, fmt, buf);
            int actual = realLen.get(0);
            if (actual <= 0 || actual > len) return;
            byte[] out = new byte[actual];
            buf.get(out);
            writeAtomic(cacheDir.resolve(key + ".bin"), out);
            writeAtomic(cacheDir.resolve(key + ".fmt"), Integer.toString(fmt.get(0)).getBytes(StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
            // Optional acceleration cache only
        }
    }

    private static void writeAtomic(Path target, byte[] data) throws Exception {
        Path tmp = Files.createTempFile(target.getParent(), "sh.", ".tmp");
        try {
            Files.write(tmp, data);
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            tmp = null;
        } finally {
            if (tmp != null) {
                try { Files.deleteIfExists(tmp); } catch (Exception ignored) { }
            }
        }
    }

    private static int compileShader(String name, int type, String src) {
        int s = glCreateShader(type);
        glShaderSource(s, src);
        glCompileShader(s);
        if (glGetShaderi(s, GL_COMPILE_STATUS) == GL_FALSE) {
            String log = glGetShaderInfoLog(s);
            glDeleteShader(s);
            throw new IllegalStateException("Shader derleme hatası (" + name + "): " + log);
        }
        return s;
    }
}
