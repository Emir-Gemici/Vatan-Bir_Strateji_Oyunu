package com.vatan.graphics;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * Her tahsis edilen GPU kaynağını (VAO, VBO/IBO, FBO, RBO, Texture, Program)
 * takip eden ve kapanışta sıfır sızıntı garantisiyle serbest bırakan kayıt defteri.
 */
public final class GpuResourceRegistry {
    private final Set<Integer> vaos = new LinkedHashSet<>();
    private final Set<Integer> buffers = new LinkedHashSet<>();
    private final Set<Integer> textures = new LinkedHashSet<>();
    private final Set<Integer> framebuffers = new LinkedHashSet<>();
    private final Set<Integer> renderbuffers = new LinkedHashSet<>();
    private final Set<Integer> programs = new LinkedHashSet<>();

    public synchronized int trackVao(int id) { if (id > 0) vaos.add(id); return id; }
    public synchronized int trackBuffer(int id) { if (id > 0) buffers.add(id); return id; }
    public synchronized int trackTexture(int id) { if (id > 0) textures.add(id); return id; }
    public synchronized int trackFramebuffer(int id) { if (id > 0) framebuffers.add(id); return id; }
    public synchronized int trackRenderbuffer(int id) { if (id > 0) renderbuffers.add(id); return id; }
    public synchronized int trackProgram(int id) { if (id > 0) programs.add(id); return id; }

    public synchronized int activeResourceCount() {
        return vaos.size() + buffers.size() + textures.size()
                + framebuffers.size() + renderbuffers.size() + programs.size();
    }

    public synchronized void disposeAll(IntConsumer deleteVao,
                                        IntConsumer deleteBuffer,
                                        IntConsumer deleteTexture,
                                        IntConsumer deleteFbo,
                                        IntConsumer deleteRbo,
                                        IntConsumer deleteProgram) {
        try {
            if (deleteProgram != null) for (int id : programs) deleteProgram.accept(id);
            if (deleteFbo != null) for (int id : framebuffers) deleteFbo.accept(id);
            if (deleteRbo != null) for (int id : renderbuffers) deleteRbo.accept(id);
            if (deleteTexture != null) for (int id : textures) deleteTexture.accept(id);
            if (deleteVao != null) for (int id : vaos) deleteVao.accept(id);
            if (deleteBuffer != null) for (int id : buffers) deleteBuffer.accept(id);
        } finally {
            programs.clear();
            framebuffers.clear();
            renderbuffers.clear();
            textures.clear();
            vaos.clear();
            buffers.clear();
        }
    }
}
