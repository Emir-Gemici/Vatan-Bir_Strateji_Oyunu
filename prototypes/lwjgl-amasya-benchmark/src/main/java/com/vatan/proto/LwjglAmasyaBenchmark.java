package com.vatan.proto;

import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.zip.GZIPInputStream;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL31.*;
import static org.lwjgl.opengl.GL33.*;

/**
 * Isolated LWJGL 3 OpenGL 3.3 Core benchmark prototype rendering the exact same
 * NASA SRTM Ottoman/Amasya terrain as VATAN's JavaFX 21 WarMap3DView, featuring:
 *  - 2-pass 2048x2048 PCF directional shadow map
 *  - Cook-Torrance GGX PBR terrain & 16th-century architecture shading
 *  - Fresnel animated reflective sea shader with shoreline foam
 *  - Exponential height + distance golden-hour atmospheric fog
 *  - GPU-instanced pine forest (1,200 trees in 1 draw call casting real shadows)
 */
public final class LwjglAmasyaBenchmark {
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;
    private static final int SHADOW_SIZE = 2048;
    private static final float MAP_W = 140.0f;
    private static final float MAP_D = 88.0f;
    private static final float MAX_H = 7.6f;
    private static final int WARMUP_FRAMES = 25;
    private static final List<Integer> ALL_BUFFERS = new ArrayList<>();
    private static final int BENCH_FRAMES = 180;

    private record DemData(int cols, int rows, float[][] heights, boolean[][] land,
                           double minLon, double maxLon, double minLat, double maxLat) {
        float sampleH(float nx, float nz) {
            float u = (nx + 1f) * 0.5f;
            float v = (1f - nz) * 0.5f;
            float fc = Math.max(0f, Math.min(cols - 1.001f, u * (cols - 1)));
            float fr = Math.max(0f, Math.min(rows - 1.001f, v * (rows - 1)));
            int c0 = (int) fc, r0 = (int) fr;
            float tx = fc - c0, tz = fr - r0;
            float h00 = heights[r0][c0], h10 = heights[r0][c0 + 1];
            float h01 = heights[r0 + 1][c0], h11 = heights[r0 + 1][c0 + 1];
            return (h00 * (1 - tx) + h10 * tx) * (1 - tz) + (h01 * (1 - tx) + h11 * tx) * tz;
        }
        float worldX(double lon) { return (float) (((lon - minLon) / (maxLon - minLon)) * 2.0 - 1.0) * (MAP_W * 0.5f); }
        float worldZ(double lat) { return (float) (1.0 - ((lat - minLat) / (maxLat - minLat)) * 2.0) * (MAP_D * 0.5f); }
        float worldYAtLonLat(double lon, double lat) {
            float nx = (float) (((lon - minLon) / (maxLon - minLon)) * 2.0 - 1.0);
            float nz = (float) (((lat - minLat) / (maxLat - minLat)) * 2.0 - 1.0);
            return Math.max(0.0f, (float) Math.pow(Math.max(0f, sampleH(nx, nz)), 0.90)) * MAX_H;
        }
    }

    public static void main(String[] args) throws Exception {
        Path repoRoot = resolveRepoRoot();
        Path demPath = repoRoot.resolve("src/main/resources/geo/ottoman_dem.bin.gz");
        Path texPath = repoRoot.resolve("src/main/resources/geo/ottoman_ch1_1553.png");
        Path outPng = repoRoot.resolve("docs/screenshots/prototype_lwjgl_amasya.png");

        DemData dem = loadDem(demPath.toFile());

        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new IllegalStateException("GLFW init failed");

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        glfwWindowHint(GLFW_VISIBLE, GLFW_TRUE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        glfwWindowHint(GLFW_SAMPLES, 4);

        long window = glfwCreateWindow(WIDTH, HEIGHT, "VATAN v5.2 — LWJGL 3 OpenGL PBR Prototype (Amasya)", MemoryUtil.NULL, MemoryUtil.NULL);
        if (window == MemoryUtil.NULL) throw new IllegalStateException("GLFW window failed");

        glfwMakeContextCurrent(window);
        glfwSwapInterval(0); // Uncapped for real raw GPU throughput measurement
        GL.createCapabilities();

        String renderer = glGetString(GL_RENDERER);
        String version = glGetString(GL_VERSION);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_MULTISAMPLE);
        glEnable(GL_CULL_FACE);

        // Compile shaders
        int skyProg = createProgram(SKY_VS, SKY_FS);
        int shadowProg = createProgram(SHADOW_VS, SHADOW_FS);
        int shadowInstProg = createProgram(SHADOW_INST_VS, SHADOW_FS);
        int pbrProg = createProgram(PBR_VS, PBR_FS);
        int pbrInstProg = createProgram(PBR_INST_VS, PBR_FS);
        int waterProg = createProgram(WATER_VS, WATER_FS);

        // Shadow map FBO
        int shadowFbo = glGenFramebuffers();
        int shadowTex = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, shadowTex);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_DEPTH_COMPONENT, SHADOW_SIZE, SHADOW_SIZE, 0, GL_DEPTH_COMPONENT, GL_FLOAT, (ByteBuffer) null);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_BORDER);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_BORDER);
        glTexParameterfv(GL_TEXTURE_2D, GL_TEXTURE_BORDER_COLOR, new float[]{1f, 1f, 1f, 1f});
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL);
        glBindFramebuffer(GL_FRAMEBUFFER, shadowFbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, shadowTex, 0);
        glDrawBuffer(GL_NONE);
        glReadBuffer(GL_NONE);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Shadow FBO incomplete");
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);

        // Upload terrain texture
        int terrainTex = loadTexture(texPath.toFile());

        // Build terrain mesh
        MeshGpu terrain = buildTerrainGpu(dem);
        // Build architecture mesh (Payitaht 4-minaret mosque + Amasya castle + Anatolia fortresses)
        MeshGpu arch = buildArchitectureGpu(dem);
        // Build GPU-instanced pine forest (1,200 trees in 1 draw call!)
        InstancedForestGpu forest = buildForestGpu(dem, 1200);
        // Build water plane
        MeshGpu water = buildWaterGpu();
        // Fullscreen sky triangle
        int skyVao = glGenVertexArrays();

        // Camera & golden-hour directional sun (sweeping low angle for dramatic castle & mountain shadows)
        float[] eye = new float[]{-8.0f, 44.0f, 66.0f};
        float[] target = new float[]{2.0f, 1.2f, -3.5f};
        float[] up = new float[]{0f, 1f, 0f};
        float[] sunDir = normalize(new float[]{0.70f, 0.34f, 0.44f});
        float[] lightPos = new float[]{sunDir[0] * 105f, sunDir[1] * 105f, sunDir[2] * 105f};

        float[] proj = perspective((float) Math.toRadians(42.0), (float) WIDTH / HEIGHT, 0.5f, 450.0f);
        float[] view = lookAt(eye, target, up);
        float[] vp = multiply(proj, view);
        float[] lightProj = ortho(-78f, 78f, -62f, 62f, 15f, 210f);
        float[] lightView = lookAt(lightPos, new float[]{0f, 2f, 0f}, new float[]{0f, 1f, 0f});
        float[] lightSpace = multiply(lightProj, lightView);

        // Prepare matrices
        FloatBuffer vpBuf = BufferUtils.createFloatBuffer(16);
        FloatBuffer lsBuf = BufferUtils.createFloatBuffer(16);
        FloatBuffer idBuf = BufferUtils.createFloatBuffer(16);
        float[] identity = identity();
        vpBuf.put(vp).flip();
        lsBuf.put(lightSpace).flip();
        idBuf.put(identity).flip();

        ThreadMXBean tmb = ManagementFactory.getThreadMXBean();
        double[] frameMs = new double[BENCH_FRAMES];
        long benchStartWall = 0L;
        long benchStartCpu = 0L;

        int totalFrames = WARMUP_FRAMES + BENCH_FRAMES;
        for (int f = 0; f < totalFrames; f++) {
            float time = f * 0.016f;
            long t0 = System.nanoTime();
            if (f == WARMUP_FRAMES) {
                benchStartWall = t0;
                benchStartCpu = tmb.getCurrentThreadCpuTime();
            }

            // Slight cinematic orbit during benchmark
            float angle = (f - WARMUP_FRAMES) * 0.0020f;
            float camX = -8.0f + (float) Math.sin(angle) * 7.0f;
            float camZ = 66.0f + (float) Math.cos(angle) * 3.0f;
            float[] curEye = new float[]{camX, 44.0f, camZ};
            view = lookAt(curEye, target, up);
            vp = multiply(proj, view);
            vpBuf.clear(); vpBuf.put(vp).flip();

            // PASS 1: 2048x2048 Directional Shadow Map
            glViewport(0, 0, SHADOW_SIZE, SHADOW_SIZE);
            glBindFramebuffer(GL_FRAMEBUFFER, shadowFbo);
            glClear(GL_DEPTH_BUFFER_BIT);
            glCullFace(GL_FRONT);

            glUseProgram(shadowProg);
            glUniformMatrix4fv(glGetUniformLocation(shadowProg, "uLightSpace"), false, lsBuf);
            glUniformMatrix4fv(glGetUniformLocation(shadowProg, "uModel"), false, idBuf);
            glBindVertexArray(terrain.vao);
            glDrawElements(GL_TRIANGLES, terrain.indexCount, GL_UNSIGNED_INT, 0);
            glBindVertexArray(arch.vao);
            glDrawElements(GL_TRIANGLES, arch.indexCount, GL_UNSIGNED_INT, 0);

            glUseProgram(shadowInstProg);
            glUniformMatrix4fv(glGetUniformLocation(shadowInstProg, "uLightSpace"), false, lsBuf);
            glBindVertexArray(forest.vao);
            glDrawElementsInstanced(GL_TRIANGLES, forest.indexCount, GL_UNSIGNED_INT, 0, forest.instanceCount);
            glCullFace(GL_BACK);

            // PASS 2: Main PBR + Sky + Reflective Fresnel Water + Atmospheric Fog
            glBindFramebuffer(GL_FRAMEBUFFER, 0);
            glViewport(0, 0, WIDTH, HEIGHT);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            // Sky dome backdrop
            glDisable(GL_DEPTH_TEST);
            glUseProgram(skyProg);
            glUniform3f(glGetUniformLocation(skyProg, "uSunDir"), sunDir[0], sunDir[1], sunDir[2]);
            glBindVertexArray(skyVao);
            glDrawArrays(GL_TRIANGLES, 0, 3);
            glEnable(GL_DEPTH_TEST);

            // Terrain (textured PBR + shadows + fog)
            glUseProgram(pbrProg);
            glUniformMatrix4fv(glGetUniformLocation(pbrProg, "uVP"), false, vpBuf);
            glUniformMatrix4fv(glGetUniformLocation(pbrProg, "uModel"), false, idBuf);
            glUniformMatrix4fv(glGetUniformLocation(pbrProg, "uLightSpace"), false, lsBuf);
            glUniform3f(glGetUniformLocation(pbrProg, "uCamPos"), curEye[0], curEye[1], curEye[2]);
            glUniform3f(glGetUniformLocation(pbrProg, "uSunDir"), sunDir[0], sunDir[1], sunDir[2]);
            glUniform1i(glGetUniformLocation(pbrProg, "uUseTex"), 1);
            glUniform1f(glGetUniformLocation(pbrProg, "uRoughness"), 0.80f);
            glUniform1f(glGetUniformLocation(pbrProg, "uMetallic"), 0.04f);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, terrainTex);
            glUniform1i(glGetUniformLocation(pbrProg, "uAlbedoTex"), 0);
            glActiveTexture(GL_TEXTURE1);
            glBindTexture(GL_TEXTURE_2D, shadowTex);
            glUniform1i(glGetUniformLocation(pbrProg, "uShadowMap"), 1);
            glBindVertexArray(terrain.vao);
            glDrawElements(GL_TRIANGLES, terrain.indexCount, GL_UNSIGNED_INT, 0);

            // Architecture (vertex-colored PBR limestone, lead domes, gold finials)
            glUniform1i(glGetUniformLocation(pbrProg, "uUseTex"), 0);
            glUniform1f(glGetUniformLocation(pbrProg, "uRoughness"), 0.42f);
            glUniform1f(glGetUniformLocation(pbrProg, "uMetallic"), 0.22f);
            glBindVertexArray(arch.vao);
            glDrawElements(GL_TRIANGLES, arch.indexCount, GL_UNSIGNED_INT, 0);

            // GPU-Instanced Forest (1,200 pine trees, 1 draw call!)
            glUseProgram(pbrInstProg);
            glUniformMatrix4fv(glGetUniformLocation(pbrInstProg, "uVP"), false, vpBuf);
            glUniformMatrix4fv(glGetUniformLocation(pbrInstProg, "uLightSpace"), false, lsBuf);
            glUniform3f(glGetUniformLocation(pbrInstProg, "uCamPos"), curEye[0], curEye[1], curEye[2]);
            glUniform3f(glGetUniformLocation(pbrInstProg, "uSunDir"), sunDir[0], sunDir[1], sunDir[2]);
            glUniform1i(glGetUniformLocation(pbrInstProg, "uUseTex"), 0);
            glUniform1f(glGetUniformLocation(pbrInstProg, "uRoughness"), 0.78f);
            glUniform1f(glGetUniformLocation(pbrInstProg, "uMetallic"), 0.0f);
            glActiveTexture(GL_TEXTURE1);
            glBindTexture(GL_TEXTURE_2D, shadowTex);
            glUniform1i(glGetUniformLocation(pbrInstProg, "uShadowMap"), 1);
            glBindVertexArray(forest.vao);
            glDrawElementsInstanced(GL_TRIANGLES, forest.indexCount, GL_UNSIGNED_INT, 0, forest.instanceCount);

            // Animated Fresnel Water with shoreline foam & golden sun glint
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
            glUseProgram(waterProg);
            glUniformMatrix4fv(glGetUniformLocation(waterProg, "uVP"), false, vpBuf);
            glUniform3f(glGetUniformLocation(waterProg, "uCamPos"), curEye[0], curEye[1], curEye[2]);
            glUniform3f(glGetUniformLocation(waterProg, "uSunDir"), sunDir[0], sunDir[1], sunDir[2]);
            glUniform1f(glGetUniformLocation(waterProg, "uTime"), time);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, terrainTex);
            glUniform1i(glGetUniformLocation(waterProg, "uTerrainMap"), 0);
            glBindVertexArray(water.vao);
            glDrawElements(GL_TRIANGLES, water.indexCount, GL_UNSIGNED_INT, 0);
            glDisable(GL_BLEND);

            if (f == WARMUP_FRAMES + 30) {
                saveFramebufferPng(outPng.toFile());
            }

            glfwSwapBuffers(window);
            glfwPollEvents();
            long t1 = System.nanoTime();
            if (f >= WARMUP_FRAMES) {
                frameMs[f - WARMUP_FRAMES] = (t1 - t0) / 1_000_000.0;
            }
        }

        long totalWallNs = System.nanoTime() - benchStartWall;
        long totalCpuNs = tmb.getCurrentThreadCpuTime() - benchStartCpu;
        double fps = BENCH_FRAMES / (totalWallNs / 1_000_000_000.0);
        double avgMs = Arrays.stream(frameMs).average().orElse(0.0);
        double[] sorted = frameMs.clone();
        Arrays.sort(sorted);
        double p95Ms = sorted[(int) Math.min(sorted.length - 1, Math.floor(sorted.length * 0.95))];
        Runtime rt = Runtime.getRuntime();
        double heapMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
        int totalTris = (terrain.indexCount + arch.indexCount + water.indexCount) / 3 + (forest.indexCount / 3) * forest.instanceCount;

        System.out.println("{");
        System.out.println("  \"engine\": \"LWJGL 3.3.4 / OpenGL 3.3 Core\",");
        System.out.println("  \"gpuRenderer\": \"" + renderer + "\",");
        System.out.println("  \"glVersion\": \"" + version + "\",");
        System.out.println("  \"resolution\": \"" + WIDTH + "x" + HEIGHT + "\",");
        System.out.println("  \"shadowMap\": \"" + SHADOW_SIZE + "x" + SHADOW_SIZE + " PCF\",");
        System.out.println("  \"instancedTrees\": " + forest.instanceCount + ",");
        System.out.println("  \"totalTriangles\": " + totalTris + ",");
        System.out.printf(java.util.Locale.US, "  \"fps\": %.2f,%n", fps);
        System.out.printf(java.util.Locale.US, "  \"avgFrameMs\": %.2f,%n", avgMs);
        System.out.printf(java.util.Locale.US, "  \"p95FrameMs\": %.2f,%n", p95Ms);
        System.out.printf(java.util.Locale.US, "  \"cpuTimeMs\": %.1f,%n", totalCpuNs / 1_000_000.0);
        System.out.printf(java.util.Locale.US, "  \"heapUsedMb\": %.2f,%n", heapMb);
        System.out.println("  \"screenshot\": \"" + outPng.toString().replace('\\', '/') + "\"");
        System.out.println("}");

        // Cleanup GPU resources cleanly (buffers + VAOs + FBOs + shaders + GLFW)
        for (int b : ALL_BUFFERS) glDeleteBuffers(b);
        ALL_BUFFERS.clear();
        glDeleteFramebuffers(shadowFbo);
        glDeleteTextures(shadowTex);
        glDeleteTextures(terrainTex);
        glDeleteVertexArrays(terrain.vao);
        glDeleteVertexArrays(arch.vao);
        glDeleteVertexArrays(forest.vao);
        glDeleteVertexArrays(water.vao);
        glDeleteVertexArrays(skyVao);
        glDeleteProgram(skyProg);
        glDeleteProgram(shadowProg);
        glDeleteProgram(shadowInstProg);
        glDeleteProgram(pbrProg);
        glDeleteProgram(pbrInstProg);
        glDeleteProgram(waterProg);
        glfwDestroyWindow(window);
        glfwTerminate();
        GLFWErrorCallback cb = glfwSetErrorCallback(null);
        if (cb != null) cb.free();
    }

    private static Path resolveRepoRoot() {
        Path cur = Path.of("").toAbsolutePath();
        while (cur != null) {
            if (cur.resolve("src/main/resources/geo/ottoman_dem.bin.gz").toFile().exists()) return cur;
            cur = cur.getParent();
        }
        throw new IllegalStateException("Repo root with ottoman_dem.bin.gz not found");
    }

    private static DemData loadDem(File gzFile) throws IOException {
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(new FileInputStream(gzFile)))) {
            in.readInt(); // magic
            in.readInt(); // version
            int cols = in.readInt();
            int rows = in.readInt();
            double minLon = in.readDouble();
            double maxLon = in.readDouble();
            double minLat = in.readDouble();
            double maxLat = in.readDouble();
            float maxElevM = in.readFloat();
            double normDiv = Math.max(1000.0, maxElevM);
            float[][] h = new float[rows][cols];
            boolean[][] land = new boolean[rows][cols];
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    short m = in.readShort();
                    land[r][c] = m > 0;
                    h[r][c] = m > 0 ? (float) Math.max(0.035, Math.min(1.0, Math.pow(m / normDiv, 0.78))) : 0.0f;
                }
            }
            return new DemData(cols, rows, h, land, minLon, maxLon, minLat, maxLat);
        }
    }

    private record MeshGpu(int vao, int indexCount) {}
    private record InstancedForestGpu(int vao, int indexCount, int instanceCount) {}

    private static MeshGpu buildTerrainGpu(DemData dem) {
        int rows = dem.rows(), cols = dem.cols();
        float[] pos = new float[rows * cols * 3];
        float[] nrm = new float[rows * cols * 3];
        float[] uv = new float[rows * cols * 2];
        float[] col = new float[rows * cols * 3];
        int[] idx = new int[(rows - 1) * (cols - 1) * 6];

        for (int r = 0; r < rows; r++) {
            float v = r / (float) (rows - 1);
            float z = (v - 0.5f) * MAP_D;
            for (int c = 0; c < cols; c++) {
                float u = c / (float) (cols - 1);
                float x = (u - 0.5f) * MAP_W;
                float hNorm = dem.heights()[r][c];
                float y = (float) Math.pow(Math.max(0f, hNorm), 0.90) * MAX_H;
                if (!dem.land()[r][c]) y = -0.35f;
                int vi = r * cols + c;
                pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z;
                uv[vi * 2] = u; uv[vi * 2 + 1] = v;
                col[vi * 3] = 1f; col[vi * 3 + 1] = 1f; col[vi * 3 + 2] = 1f;
            }
        }
        int ii = 0;
        for (int r = 0; r < rows - 1; r++) {
            for (int c = 0; c < cols - 1; c++) {
                int a = r * cols + c;
                int b = a + 1;
                int d = a + cols;
                int e = d + 1;
                idx[ii++] = a; idx[ii++] = d; idx[ii++] = b;
                idx[ii++] = b; idx[ii++] = d; idx[ii++] = e;
            }
        }
        // Smooth vertex normals
        for (int i = 0; i < idx.length; i += 3) {
            int i0 = idx[i], i1 = idx[i + 1], i2 = idx[i + 2];
            float ax = pos[i1 * 3] - pos[i0 * 3], ay = pos[i1 * 3 + 1] - pos[i0 * 3 + 1], az = pos[i1 * 3 + 2] - pos[i0 * 3 + 2];
            float bx = pos[i2 * 3] - pos[i0 * 3], by = pos[i2 * 3 + 1] - pos[i0 * 3 + 1], bz = pos[i2 * 3 + 2] - pos[i0 * 3 + 2];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            for (int v : new int[]{i0, i1, i2}) { nrm[v * 3] += nx; nrm[v * 3 + 1] += ny; nrm[v * 3 + 2] += nz; }
        }
        for (int v = 0; v < rows * cols; v++) {
            float l = (float) Math.sqrt(nrm[v * 3] * nrm[v * 3] + nrm[v * 3 + 1] * nrm[v * 3 + 1] + nrm[v * 3 + 2] * nrm[v * 3 + 2]);
            if (l > 1e-5f) { nrm[v * 3] /= l; nrm[v * 3 + 1] /= l; nrm[v * 3 + 2] /= l; }
            else { nrm[v * 3 + 1] = 1f; }
        }
        return uploadMesh(pos, nrm, uv, col, idx);
    }

    private static MeshGpu buildWaterGpu() {
        float hw = MAP_W * 0.52f, hd = MAP_D * 0.52f;
        float[] pos = {-hw, 0.08f, -hd, hw, 0.08f, -hd, hw, 0.08f, hd, -hw, 0.08f, hd};
        float[] nrm = {0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0};
        float[] uv = {0, 0, 1, 0, 1, 1, 0, 1};
        float[] col = {0.06f, 0.19f, 0.25f, 0.06f, 0.19f, 0.25f, 0.06f, 0.19f, 0.25f, 0.06f, 0.19f, 0.25f};
        int[] idx = {0, 2, 1, 0, 3, 2};
        return uploadMesh(pos, nrm, uv, col, idx);
    }

    private static MeshGpu buildArchitectureGpu(DemData dem) {
        List<Float> p = new ArrayList<>(), n = new ArrayList<>(), u = new ArrayList<>(), c = new ArrayList<>();
        List<Integer> idx = new ArrayList<>();
        // Istanbul Payitaht (41.01N, 28.98E): grand limestone base + lead dome + 4 slender minarets
        float ix = dem.worldX(28.98), iz = dem.worldZ(41.01), iy = dem.worldYAtLonLat(28.98, 41.01);
        addBox(p, n, u, c, idx, ix, iy + 0.7f, iz, 3.8f, 1.4f, 3.8f, 0.79f, 0.72f, 0.58f);
        addDome(p, n, u, c, idx, ix, iy + 1.3f, iz, 1.45f, 1.5f, 14, 0.36f, 0.42f, 0.46f);
        addBox(p, n, u, c, idx, ix, iy + 3.0f, iz, 0.16f, 0.55f, 0.16f, 0.90f, 0.74f, 0.34f);
        for (float[] off : new float[][]{{-1.7f, -1.7f}, {1.7f, -1.7f}, {-1.7f, 1.7f}, {1.7f, 1.7f}}) {
            addBox(p, n, u, c, idx, ix + off[0], iy + 2.1f, iz + off[1], 0.28f, 3.4f, 0.28f, 0.85f, 0.78f, 0.64f);
            addCone(p, n, u, c, idx, ix + off[0], iy + 3.8f, iz + off[1], 0.22f, 0.95f, 8, 0.28f, 0.33f, 0.38f);
        }
        // Amasya Sancak & Anatolia regional castles
        double[][] castles = {
                {35.83, 40.65, 1.25}, // Amasya
                {32.85, 39.92, 0.95}, // Ankara
                {27.43, 38.61, 0.95}, // Manisa
                {32.48, 37.87, 0.95}, // Konya
                {41.27, 39.90, 1.05}, // Erzurum
                {26.55, 41.67, 0.95}  // Edirne
        };
        for (double[] ct : castles) {
            float cx = dem.worldX(ct[0]), cz = dem.worldZ(ct[1]), cy = dem.worldYAtLonLat(ct[0], ct[1]);
            float s = (float) ct[2];
            addBox(p, n, u, c, idx, cx, cy + 0.6f * s, cz, 2.2f * s, 1.2f * s, 2.2f * s, 0.66f, 0.56f, 0.42f);
            addBox(p, n, u, c, idx, cx, cy + 1.4f * s, cz, 1.1f * s, 1.2f * s, 1.1f * s, 0.76f, 0.65f, 0.48f);
            addCone(p, n, u, c, idx, cx, cy + 2.0f * s, cz, 0.85f * s, 0.75f * s, 8, 0.62f, 0.30f, 0.24f);
        }
        return uploadMesh(toF(p), toF(n), toF(u), toF(c), toI(idx));
    }

    private static InstancedForestGpu buildForestGpu(DemData dem, int targetCount) {
        // Low-poly layered pine tree mesh
        List<Float> p = new ArrayList<>(), n = new ArrayList<>(), u = new ArrayList<>(), c = new ArrayList<>();
        List<Integer> idx = new ArrayList<>();
        addBox(p, n, u, c, idx, 0f, 0.22f, 0f, 0.14f, 0.44f, 0.14f, 0.30f, 0.20f, 0.12f);
        addCone(p, n, u, c, idx, 0f, 0.38f, 0f, 0.52f, 0.85f, 7, 0.13f, 0.28f, 0.14f);
        addCone(p, n, u, c, idx, 0f, 0.82f, 0f, 0.38f, 0.72f, 7, 0.16f, 0.34f, 0.16f);

        Random rnd = new Random(1541L);
        List<Float> inst = new ArrayList<>();
        int placed = 0, tries = 0;
        while (placed < targetCount && tries < targetCount * 20) {
            tries++;
            float nx = (rnd.nextFloat() * 1.88f) - 0.94f;
            float nz = (rnd.nextFloat() * 1.86f) - 0.93f;
            float h = dem.sampleH(nx, nz);
            if (h < 0.08f || h > 0.62f) continue;
            // Favor Anatolian & Balkan wooded belts
            float wx = nx * (MAP_W * 0.5f);
            float wz = -nz * (MAP_D * 0.5f);
            float wy = (float) Math.pow(h, 0.90) * MAX_H - 0.05f;
            float scale = 0.65f + rnd.nextFloat() * 0.72f;
            inst.add(wx); inst.add(wy); inst.add(wz); inst.add(scale);
            placed++;
        }

        int vao = glGenVertexArrays();
        glBindVertexArray(vao);
        uploadAttrib(0, 3, toF(p));
        uploadAttrib(1, 3, toF(n));
        uploadAttrib(2, 2, toF(u));
        uploadAttrib(3, 3, toF(c));
        int ibo = glGenBuffers();
        ALL_BUFFERS.add(ibo);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        int[] indices = toI(idx);
        IntBuffer ib = BufferUtils.createIntBuffer(indices.length);
        ib.put(indices).flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, ib, GL_STATIC_DRAW);

        int instVbo = glGenBuffers();
        ALL_BUFFERS.add(instVbo);
        glBindBuffer(GL_ARRAY_BUFFER, instVbo);
        float[] instArr = toF(inst);
        FloatBuffer instBuf = BufferUtils.createFloatBuffer(instArr.length);
        instBuf.put(instArr).flip();
        glBufferData(GL_ARRAY_BUFFER, instBuf, GL_STATIC_DRAW);
        glEnableVertexAttribArray(4);
        glVertexAttribPointer(4, 4, GL_FLOAT, false, 16, 0);
        glVertexAttribDivisor(4, 1);

        glBindVertexArray(0);
        return new InstancedForestGpu(vao, indices.length, placed);
    }

    private static void addBox(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                               float cx, float cy, float cz, float sx, float sy, float sz, float r, float g, float b) {
        float hx = sx * 0.5f, hy = sy * 0.5f, hz = sz * 0.5f;
        float[][][] faces = {
                {{cx-hx,cy-hy,cz+hz},{cx+hx,cy-hy,cz+hz},{cx+hx,cy+hy,cz+hz},{cx-hx,cy+hy,cz+hz},{0,0,1}},
                {{cx+hx,cy-hy,cz-hz},{cx-hx,cy-hy,cz-hz},{cx-hx,cy+hy,cz-hz},{cx+hx,cy+hy,cz-hz},{0,0,-1}},
                {{cx-hx,cy+hy,cz+hz},{cx+hx,cy+hy,cz+hz},{cx+hx,cy+hy,cz-hz},{cx-hx,cy+hy,cz-hz},{0,1,0}},
                {{cx-hx,cy-hy,cz-hz},{cx+hx,cy-hy,cz-hz},{cx+hx,cy-hy,cz+hz},{cx-hx,cy-hy,cz+hz},{0,-1,0}},
                {{cx+hx,cy-hy,cz+hz},{cx+hx,cy-hy,cz-hz},{cx+hx,cy+hy,cz-hz},{cx+hx,cy+hy,cz+hz},{1,0,0}},
                {{cx-hx,cy-hy,cz-hz},{cx-hx,cy-hy,cz+hz},{cx-hx,cy+hy,cz+hz},{cx-hx,cy+hy,cz-hz},{-1,0,0}}
        };
        for (float[][] f : faces) {
            int base = p.size() / 3;
            for (int k = 0; k < 4; k++) {
                p.add(f[k][0]); p.add(f[k][1]); p.add(f[k][2]);
                n.add(f[4][0]); n.add(f[4][1]); n.add(f[4][2]);
                u.add(k == 1 || k == 2 ? 1f : 0f); u.add(k >= 2 ? 1f : 0f);
                c.add(r); c.add(g); c.add(b);
            }
            idx.add(base); idx.add(base + 1); idx.add(base + 2);
            idx.add(base); idx.add(base + 2); idx.add(base + 3);
        }
    }

    private static void addCone(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                float cx, float by, float cz, float rad, float h, int segs, float r, float g, float b) {
        int base = p.size() / 3;
        p.add(cx); p.add(by + h); p.add(cz);
        n.add(0f); n.add(1f); n.add(0f);
        u.add(0.5f); u.add(1f);
        c.add(Math.min(1f, r * 1.12f)); c.add(Math.min(1f, g * 1.12f)); c.add(Math.min(1f, b * 1.12f));
        for (int i = 0; i < segs; i++) {
            double a = (i / (double) segs) * Math.PI * 2.0;
            float nx = (float) Math.cos(a), nz = (float) Math.sin(a);
            p.add(cx + nx * rad); p.add(by); p.add(cz + nz * rad);
            n.add(nx * 0.85f); n.add(0.52f); n.add(nz * 0.85f);
            u.add(i / (float) segs); u.add(0f);
            c.add(r); c.add(g); c.add(b);
        }
        for (int i = 0; i < segs; i++) {
            int next = (i + 1) % segs;
            idx.add(base); idx.add(base + 1 + next); idx.add(base + 1 + i);
        }
    }

    private static void addDome(List<Float> p, List<Float> n, List<Float> u, List<Float> c, List<Integer> idx,
                                float cx, float by, float cz, float rad, float h, int segs, float r, float g, float b) {
        addCone(p, n, u, c, idx, cx, by + h * 0.45f, cz, rad * 0.72f, h * 0.55f, segs, r, g, b);
        int base = p.size() / 3;
        for (int i = 0; i < segs; i++) {
            double a = (i / (double) segs) * Math.PI * 2.0;
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            p.add(cx + ca * rad); p.add(by); p.add(cz + sa * rad);
            n.add(ca); n.add(0.25f); n.add(sa); u.add(0f); u.add(0f); c.add(r * 0.9f); c.add(g * 0.9f); c.add(b * 0.9f);
            p.add(cx + ca * rad * 0.72f); p.add(by + h * 0.45f); p.add(cz + sa * rad * 0.72f);
            n.add(ca * 0.7f); n.add(0.7f); n.add(sa * 0.7f); u.add(1f); u.add(1f); c.add(r); c.add(g); c.add(b);
        }
        for (int i = 0; i < segs; i++) {
            int ni = (i + 1) % segs;
            int a = base + i * 2, b0 = a + 1, d = base + ni * 2, e = d + 1;
            idx.add(a); idx.add(d); idx.add(b0);
            idx.add(b0); idx.add(d); idx.add(e);
        }
    }

    private static MeshGpu uploadMesh(float[] pos, float[] nrm, float[] uv, float[] col, int[] idx) {
        int vao = glGenVertexArrays();
        glBindVertexArray(vao);
        uploadAttrib(0, 3, pos);
        uploadAttrib(1, 3, nrm);
        uploadAttrib(2, 2, uv);
        uploadAttrib(3, 3, col);
        int ibo = glGenBuffers();
        ALL_BUFFERS.add(ibo);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        IntBuffer ib = BufferUtils.createIntBuffer(idx.length);
        ib.put(idx).flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, ib, GL_STATIC_DRAW);
        glBindVertexArray(0);
        return new MeshGpu(vao, idx.length);
    }

    private static void uploadAttrib(int loc, int size, float[] data) {
        int vbo = glGenBuffers();
        ALL_BUFFERS.add(vbo);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        FloatBuffer fb = BufferUtils.createFloatBuffer(data.length);
        fb.put(data).flip();
        glBufferData(GL_ARRAY_BUFFER, fb, GL_STATIC_DRAW);
        glEnableVertexAttribArray(loc);
        glVertexAttribPointer(loc, size, GL_FLOAT, false, 0, 0);
    }

    private static int loadTexture(File file) throws IOException {
        BufferedImage img = ImageIO.read(file);
        int w = img.getWidth(), h = img.getHeight();
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = img.getRGB(x, y);
                buf.put((byte) ((argb >> 16) & 0xFF));
                buf.put((byte) ((argb >> 8) & 0xFF));
                buf.put((byte) (argb & 0xFF));
                buf.put((byte) ((argb >> 24) & 0xFF));
            }
        }
        buf.flip();
        int tex = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, tex);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, buf);
        glGenerateMipmap(GL_TEXTURE_2D);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        return tex;
    }

    private static void saveFramebufferPng(File file) throws IOException {
        file.getParentFile().mkdirs();
        ByteBuffer buf = BufferUtils.createByteBuffer(WIDTH * HEIGHT * 4);
        glReadPixels(0, 0, WIDTH, HEIGHT, GL_RGBA, GL_UNSIGNED_BYTE, buf);
        BufferedImage img = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < HEIGHT; y++) {
            int row = (HEIGHT - 1 - y) * WIDTH * 4;
            for (int x = 0; x < WIDTH; x++) {
                int i = row + x * 4;
                int r = buf.get(i) & 0xFF;
                int g = buf.get(i + 1) & 0xFF;
                int b = buf.get(i + 2) & 0xFF;
                img.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }
        ImageIO.write(img, "png", file);
    }

    private static int createProgram(String vs, String fs) {
        int v = compile(GL_VERTEX_SHADER, vs);
        int f = compile(GL_FRAGMENT_SHADER, fs);
        int p = glCreateProgram();
        glAttachShader(p, v); glAttachShader(p, f);
        glLinkProgram(p);
        if (glGetProgrami(p, GL_LINK_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Link error: " + glGetProgramInfoLog(p));
        }
        glDeleteShader(v); glDeleteShader(f);
        return p;
    }

    private static int compile(int type, String src) {
        int s = glCreateShader(type);
        glShaderSource(s, src);
        glCompileShader(s);
        if (glGetShaderi(s, GL_COMPILE_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Shader error: " + glGetShaderInfoLog(s));
        }
        return s;
    }

    private static float[] toF(List<Float> l) { float[] a = new float[l.size()]; for (int i = 0; i < l.size(); i++) a[i] = l.get(i); return a; }
    private static int[] toI(List<Integer> l) { int[] a = new int[l.size()]; for (int i = 0; i < l.size(); i++) a[i] = l.get(i); return a; }
    private static float[] identity() { return new float[]{1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1}; }
    private static float[] normalize(float[] v) {
        float l = (float) Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]);
        return new float[]{v[0]/l, v[1]/l, v[2]/l};
    }
    private static float[] cross(float[] a, float[] b) {
        return new float[]{a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]};
    }
    private static float dot(float[] a, float[] b) { return a[0]*b[0] + a[1]*b[1] + a[2]*b[2]; }
    private static float[] lookAt(float[] eye, float[] center, float[] up) {
        float[] f = normalize(new float[]{center[0]-eye[0], center[1]-eye[1], center[2]-eye[2]});
        float[] s = normalize(cross(f, up));
        float[] u = cross(s, f);
        return new float[]{
                s[0], u[0], -f[0], 0,
                s[1], u[1], -f[1], 0,
                s[2], u[2], -f[2], 0,
                -dot(s, eye), -dot(u, eye), dot(f, eye), 1
        };
    }
    private static float[] perspective(float fov, float aspect, float n, float f) {
        float t = (float) Math.tan(fov * 0.5f);
        return new float[]{
                1/(aspect*t), 0, 0, 0,
                0, 1/t, 0, 0,
                0, 0, -(f+n)/(f-n), -1,
                0, 0, -(2*f*n)/(f-n), 0
        };
    }
    private static float[] ortho(float l, float r, float b, float t, float n, float f) {
        return new float[]{
                2/(r-l), 0, 0, 0,
                0, 2/(t-b), 0, 0,
                0, 0, -2/(f-n), 0,
                -(r+l)/(r-l), -(t+b)/(t-b), -(f+n)/(f-n), 1
        };
    }
    private static float[] multiply(float[] a, float[] b) {
        float[] m = new float[16];
        for (int c = 0; c < 4; c++) {
            for (int r = 0; r < 4; r++) {
                float sum = 0;
                for (int k = 0; k < 4; k++) sum += a[k * 4 + r] * b[c * 4 + k];
                m[c * 4 + r] = sum;
            }
        }
        return m;
    }

    // ---------- GLSL 3.30 CORE SHADERS ----------
    private static final String SKY_VS = """
            #version 330 core
            out vec2 vUv;
            void main() {
                vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                vUv = p;
                gl_Position = vec4(p * 2.0 - 1.0, 0.9999, 1.0);
            }
            """;
    private static final String SKY_FS = """
            #version 330 core
            in vec2 vUv;
            out vec4 FragColor;
            uniform vec3 uSunDir;
            void main() {
                vec3 top = vec3(0.08, 0.14, 0.24);
                vec3 mid = vec3(0.28, 0.22, 0.17);
                vec3 hor = vec3(0.76, 0.52, 0.30);
                float h = clamp(vUv.y, 0.0, 1.0);
                vec3 col = mix(hor, mid, smoothstep(0.0, 0.48, h));
                col = mix(col, top, smoothstep(0.35, 1.0, h));
                float sunGlow = pow(max(0.0, 1.0 - distance(vUv, vec2(0.76, 0.62)) * 2.2), 4.0);
                col += vec3(0.98, 0.78, 0.45) * sunGlow * 0.45;
                FragColor = vec4(col, 1.0);
            }
            """;
    private static final String SHADOW_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            uniform mat4 uLightSpace;
            uniform mat4 uModel;
            void main() { gl_Position = uLightSpace * uModel * vec4(aPos, 1.0); }
            """;
    private static final String SHADOW_INST_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=4) in vec4 aInst;
            uniform mat4 uLightSpace;
            void main() {
                vec3 wp = aPos * aInst.w + aInst.xyz;
                gl_Position = uLightSpace * vec4(wp, 1.0);
            }
            """;
    private static final String SHADOW_FS = "#version 330 core\nvoid main() {}\n";

    private static final String PBR_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            uniform mat4 uVP;
            uniform mat4 uModel;
            uniform mat4 uLightSpace;
            out vec3 vWorldPos;
            out vec3 vNrm;
            out vec2 vUv;
            out vec3 vCol;
            out vec4 vLightPos;
            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vWorldPos = wp.xyz;
                vNrm = mat3(uModel) * aNrm;
                vUv = aUv;
                vCol = aCol;
                vLightPos = uLightSpace * wp;
                gl_Position = uVP * wp;
            }
            """;
    private static final String PBR_INST_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            layout(location=4) in vec4 aInst;
            uniform mat4 uVP;
            uniform mat4 uLightSpace;
            out vec3 vWorldPos;
            out vec3 vNrm;
            out vec2 vUv;
            out vec3 vCol;
            out vec4 vLightPos;
            void main() {
                vec3 wp = aPos * aInst.w + aInst.xyz;
                vWorldPos = wp;
                vNrm = aNrm;
                vUv = aUv;
                vCol = aCol;
                vLightPos = uLightSpace * vec4(wp, 1.0);
                gl_Position = uVP * vec4(wp, 1.0);
            }
            """;
    private static final String PBR_FS = """
            #version 330 core
            in vec3 vWorldPos;
            in vec3 vNrm;
            in vec2 vUv;
            in vec3 vCol;
            in vec4 vLightPos;
            out vec4 FragColor;
            uniform vec3 uCamPos;
            uniform vec3 uSunDir;
            uniform int uUseTex;
            uniform float uRoughness;
            uniform float uMetallic;
            uniform sampler2D uAlbedoTex;
            uniform sampler2DShadow uShadowMap;
            const float PI = 3.14159265;
            float distributionGGX(vec3 N, vec3 H, float r) {
                float a = r * r; float a2 = a * a;
                float ndh = max(dot(N, H), 0.0);
                float d = (ndh * ndh * (a2 - 1.0) + 1.0);
                return a2 / max(PI * d * d, 0.0001);
            }
            float calcShadow(vec4 lp, vec3 N, vec3 L) {
                vec3 proj = lp.xyz / lp.w * 0.5 + 0.5;
                if (proj.z > 1.0 || proj.x < 0.0 || proj.x > 1.0 || proj.y < 0.0 || proj.y > 1.0) return 1.0;
                float bias = max(0.0022 * (1.0 - dot(N, L)), 0.0007);
                vec2 texel = 1.0 / vec2(2048.0);
                float sum = 0.0;
                for (int x = -1; x <= 1; x++)
                    for (int y = -1; y <= 1; y++)
                        sum += texture(uShadowMap, vec3(proj.xy + vec2(x, y) * texel, proj.z - bias));
                return sum / 9.0;
            }
            void main() {
                vec3 albedo = uUseTex == 1 ? texture(uAlbedoTex, vUv).rgb : vCol;
                albedo = pow(albedo, vec3(2.2));
                vec3 N = normalize(vNrm);
                vec3 L = normalize(uSunDir);
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 H = normalize(L + V);
                float NdotL = max(dot(N, L), 0.0);
                float NdotV = max(dot(N, V), 0.001);
                float D = distributionGGX(N, H, uRoughness);
                vec3 F0 = mix(vec3(0.04), albedo, uMetallic);
                vec3 F = F0 + (1.0 - F0) * pow(1.0 - max(dot(H, V), 0.0), 5.0);
                vec3 spec = (D * F) * 0.35;
                vec3 kD = (1.0 - F) * (1.0 - uMetallic);
                vec3 sunCol = vec3(1.85, 1.42, 0.96);
                float shadow = calcShadow(vLightPos, N, L);
                vec3 direct = (kD * albedo / PI + spec) * sunCol * NdotL * mix(0.20, 1.0, shadow);
                // Cool sky / warm earth hemisphere fill for crisp silhouette separation
                vec3 ambient = mix(vec3(0.06, 0.05, 0.04), vec3(0.11, 0.16, 0.24), N.y * 0.5 + 0.5) * albedo * 0.85;
                vec3 color = ambient + direct;
                // Subtle horizon-only exponential atmospheric haze
                float dist = length(uCamPos - vWorldPos);
                float hFactor = exp(-max(vWorldPos.y, 0.0) * 0.22);
                float fog = clamp((dist - 78.0) / 140.0, 0.0, 1.0) * (0.45 + 0.55 * hFactor);
                vec3 fogCol = vec3(0.28, 0.22, 0.17);
                color = mix(color, fogCol, fog * 0.52);
                // ACES filmic tone mapping & gamma
                color = (color * (2.51 * color + 0.03)) / (color * (2.43 * color + 0.59) + 0.14);
                color = pow(clamp(color, 0.0, 1.0), vec3(1.0 / 2.2));
                FragColor = vec4(color, 1.0);
            }
            """;

    private static final String WATER_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=2) in vec2 aUv;
            uniform mat4 uVP;
            out vec3 vWorldPos;
            out vec2 vUv;
            void main() {
                vWorldPos = aPos;
                vUv = aUv;
                gl_Position = uVP * vec4(aPos, 1.0);
            }
            """;
    private static final String WATER_FS = """
            #version 330 core
            in vec3 vWorldPos;
            in vec2 vUv;
            out vec4 FragColor;
            uniform vec3 uCamPos;
            uniform vec3 uSunDir;
            uniform float uTime;
            uniform sampler2D uTerrainMap;
            void main() {
                vec2 p = vWorldPos.xz * 0.35;
                float w1 = sin(p.x * 1.4 + uTime * 1.2) * cos(p.y * 1.1 - uTime * 0.9);
                float w2 = sin((p.x - p.y) * 2.2 + uTime * 1.7);
                vec3 N = normalize(vec3((w1 + w2) * 0.045, 1.0, (w1 - w2) * 0.045));
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 L = normalize(uSunDir);
                vec3 R = reflect(-V, N);
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 4.0);
                vec3 deep = vec3(0.02, 0.11, 0.17);
                vec3 skyRef = mix(vec3(0.42, 0.31, 0.22), vec3(0.10, 0.24, 0.38), clamp(R.y, 0.0, 1.0));
                float sunSpec = pow(max(dot(R, L), 0.0), 72.0) * 1.95;
                vec3 col = mix(deep, skyRef, 0.20 + 0.68 * fresnel) + vec3(1.0, 0.84, 0.52) * sunSpec;
                float dist = length(uCamPos - vWorldPos);
                float fog = clamp((dist - 82.0) / 145.0, 0.0, 0.55);
                col = mix(col, vec3(0.24, 0.20, 0.17), fog * 0.42);
                FragColor = vec4(col, 0.88);
            }
            """;
}
