package com.vatan.graphics;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL30.*;

/**
 * Half-resolution Planar Reflection FBO for water surfaces (Ref #1 Effect 5, FAZ 6).
 *
 * <p>All GL handles are tracked inside a dedicated {@link GpuResourceRegistry} so resize,
 * quality switches, F11 toggles, and {@code dispose()} release every FBO/texture/RBO with
 * zero leaks. Skipped automatically when water is unseen, in landlocked Ch5, or on LOW/POTATO.</p>
 */
public final class PlanarReflectionPass {
    private static final int MAX_REFL_W = 1280;
    private static final int MAX_REFL_H = 720;

    private final GpuResourceRegistry registry = new GpuResourceRegistry();
    private int fbo = 0;
    private int colorTex = 0;
    private int depthRbo = 0;
    private int width = 0;
    private int height = 0;
    private boolean validThisFrame = false;

    public int colorTexture() {
        return colorTex;
    }

    public int framebuffer() {
        return fbo;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public boolean isValidThisFrame() {
        return validThisFrame && colorTex > 0;
    }

    public void markInvalid() {
        this.validThisFrame = false;
    }

    public void markValid() {
        this.validThisFrame = (colorTex > 0);
    }

    public int activeResourceCount() {
        return registry.activeResourceCount();
    }

    public boolean ensureSize(int mainW, int mainH) {
        return ensureSize(mainW, mainH, 2);
    }

    public boolean ensureSize(int mainW, int mainH, int divisor) {
        int div = Math.max(2, Math.min(4, divisor));
        int rw = Math.max(160, Math.min(MAX_REFL_W, mainW / div));
        int rh = Math.max(90, Math.min(MAX_REFL_H, mainH / div));
        if (fbo > 0 && rw == width && rh == height) {
            return false;
        }
        dispose();
        width = rw;
        height = rh;

        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
        colorTex = registry.trackTexture(glGenTextures());
        glBindTexture(GL_TEXTURE_2D, colorTex);
        // Prefer packed 32-bit HDR float (GL_R11F_G11F_B10F: 50% less DRAM bandwidth than RGBA16F; WATER_FS reads .rgb only)
        glTexImage2D(GL_TEXTURE_2D, 0, GL_R11F_G11F_B10F, width, height, 0, GL_RGB, GL_UNSIGNED_INT_10F_11F_11F_REV, (ByteBuffer) null);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        depthRbo = registry.trackRenderbuffer(glGenRenderbuffers());
        glBindRenderbuffer(GL_RENDERBUFFER, depthRbo);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, width, height);

        fbo = registry.trackFramebuffer(glGenFramebuffers());
        glBindFramebuffer(GL_FRAMEBUFFER, fbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, colorTex, 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depthRbo);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            glBindTexture(GL_TEXTURE_2D, colorTex);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA16F, width, height, 0, GL_RGBA, GL_FLOAT, (ByteBuffer) null);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                glBindTexture(GL_TEXTURE_2D, colorTex);
                glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
                if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                    dispose();
                }
            }
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        return true;
    }

    public void dispose() {
        validThisFrame = false;
        fbo = 0;
        colorTex = 0;
        depthRbo = 0;
        width = 0;
        height = 0;
        registry.disposeAll(
                id -> glDeleteVertexArrays(id),
                id -> glDeleteBuffers(id),
                id -> glDeleteTextures(id),
                id -> glDeleteFramebuffers(id),
                id -> glDeleteRenderbuffers(id),
                id -> glDeleteProgram(id)
        );
    }
}
