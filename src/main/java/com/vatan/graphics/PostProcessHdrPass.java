package com.vatan.graphics;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * Linear HDR FBO ({@code GL_RGBA16F}) + thresholded selective half-res bloom + low-res
 * directional volumetric god-rays + optional cinematic-only camera velocity blur +
 * single-pass ACES Filmic tone mapping + split-screen clay divider (FAZ 8 & Ref #1/#3/#4).
 *
 * <p>Outputs upright Y-flipped {@code RGBA8} with alpha=1.0 into the target PBO framebuffer
 * so JavaFX HUD/cards/text remain razor-sharp AFTER post-processing with {@code IntArgbPre} intact.</p>
 */
public final class PostProcessHdrPass {

    public static final String FULLSCREEN_VS = """
            #version 330 core
            out vec2 vUv;
            void main() {
                vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                vUv = p;
                gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);
            }
            """;

    public static final String BRIGHT_EXTRACT_FS = """
            #version 330 core
            in vec2 vUv;
            out vec4 FragColor;
            uniform sampler2D uHdrTex;
            uniform float uThreshold;
            void main() {
                vec3 c = texture(uHdrTex, vUv).rgb;
                if (any(isnan(c)) || any(isinf(c))) c = vec3(0.0);
                float lum = dot(c, vec3(0.2126, 0.7152, 0.0722));
                float knee = max(0.0, lum - uThreshold);
                float weight = knee / max(lum, 0.0001);
                FragColor = vec4(min(c * weight, vec3(6.0)), 1.0);
            }
            """;

    public static final String BLUR_FS = """
            #version 330 core
            in vec2 vUv;
            out vec4 FragColor;
            uniform sampler2D uSrc;
            uniform vec2 uDir;
            void main() {
                vec3 acc = texture(uSrc, vUv).rgb * 0.227027;
                acc += texture(uSrc, vUv + uDir * 1.384615).rgb * 0.316216;
                acc += texture(uSrc, vUv - uDir * 1.384615).rgb * 0.316216;
                acc += texture(uSrc, vUv + uDir * 3.230769).rgb * 0.070270;
                acc += texture(uSrc, vUv - uDir * 3.230769).rgb * 0.070270;
                FragColor = vec4(acc, 1.0);
            }
            """;

    public static final String COMPOSITE_FS = """
            #version 330 core
            in vec2 vUv;
            out vec4 FragColor;
            uniform sampler2D uHdrTex;
            uniform sampler2D uBloomTex;
            uniform float uExposure;
            uniform float uBloomStrength;
            uniform int uBloomEnabled;
            uniform int uVolumetricEnabled;
            uniform vec2 uSunScreenUv;
            uniform float uSunVisibility;
            uniform vec3 uSunColor;
            uniform float uMotionBlurStrength;
            uniform vec2 uMotionVel;
            uniform int uFlipY;
            uniform int uSplitActive;
            uniform float uSplitRatio;
            uniform float uViewportW;
            uniform float uRainIntensity;
            uniform float uTime;

            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            float hash21(vec2 p) {
                return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
            }
            void main() {
                vec2 uv = uFlipY == 1 ? vec2(vUv.x, 1.0 - vUv.y) : vUv;
                vec3 col = texture(uHdrTex, uv).rgb;
                if (any(isnan(col)) || any(isinf(col))) col = vec3(0.0);

                // Optional subtle camera-velocity motion blur ONLY during cinematic approach
                if (uMotionBlurStrength > 0.002 && dot(uMotionVel, uMotionVel) > 0.000001) {
                    vec2 stepV = clamp(uMotionVel * uMotionBlurStrength, vec2(-0.015), vec2(0.015));
                    col = col * 0.40
                        + texture(uHdrTex, clamp(uv + stepV, 0.001, 0.999)).rgb * 0.25
                        + texture(uHdrTex, clamp(uv - stepV, 0.001, 0.999)).rgb * 0.20
                        + texture(uHdrTex, clamp(uv + stepV * 2.0, 0.001, 0.999)).rgb * 0.15;
                }

                // Selective half-res linear bloom (never applied to HUD!)
                if (uBloomEnabled == 1 && uBloomStrength > 0.001) {
                    col += texture(uBloomTex, uv).rgb * uBloomStrength;
                }

                // Low-cost directional volumetric light shafts (sun angle gated!)
                if (uVolumetricEnabled == 1 && uSunVisibility > 0.01) {
                    vec2 delta = (uSunScreenUv - uv) * (0.72 / 8.0);
                    vec2 sUv = uv;
                    float decay = 1.0;
                    float shaft = 0.0;
                    for (int i = 0; i < 8; i++) {
                        sUv += delta;
                        vec2 cUv = clamp(sUv, 0.002, 0.998);
                        float l = dot(texture(uHdrTex, cUv).rgb, vec3(0.2126, 0.7152, 0.0722));
                        shaft += smoothstep(0.68, 1.85, l) * decay * 0.11;
                        decay *= 0.84;
                    }
                    float radFade = 1.0 - smoothstep(0.15, 0.95, length(uv - uSunScreenUv));
                    col += uSunColor * shaft * radFade * uSunVisibility * 0.30;
                }

                // Crisp dual-layer slanted rain sheets strictly inside 3D map viewport (never HUD/portraits!)
                if (uRainIntensity > 0.05) {
                    vec2 rUv1 = vec2(uv.x * 64.0 + uv.y * 15.0, uv.y * 4.5 + uTime * 9.5);
                    float cell1 = floor(rUv1.x);
                    vec2 f1 = fract(rUv1);
                    float rnd1 = hash21(vec2(cell1, floor(rUv1.y) * 1.3));
                    float s1 = (1.0 - smoothstep(0.0, 0.14, abs(f1.x - 0.5))) * step(0.45, rnd1)
                             * smoothstep(0.0, 0.18, f1.y) * (1.0 - smoothstep(0.35, 1.0, f1.y));

                    vec2 rUv2 = vec2(uv.x * 112.0 + uv.y * 26.0 + 5.1, uv.y * 6.5 + uTime * 13.5);
                    float cell2 = floor(rUv2.x);
                    vec2 f2 = fract(rUv2);
                    float rnd2 = hash21(vec2(cell2 + 41.7, floor(rUv2.y) * 1.7));
                    float s2 = (1.0 - smoothstep(0.0, 0.16, abs(f2.x - 0.5))) * step(0.52, rnd2)
                             * smoothstep(0.0, 0.22, f2.y) * (1.0 - smoothstep(0.42, 1.0, f2.y));

                    // Cool overcast atmospheric storm grading + bright linear rain shafts (clearly survive ACES!)
                    float lum = dot(col, vec3(0.299, 0.587, 0.114));
                    col = mix(col, vec3(lum) * vec3(0.72, 0.88, 1.15), uRainIntensity * 0.62);
                    col += vec3(1.15, 1.32, 1.55) * (s1 * 0.52 + s2 * 0.34) * uRainIntensity;
                }

                // Single-pass ACES Filmic tone mapping + sRGB encode
                col = aces(col * uExposure);
                col = pow(max(col, vec3(0.0)), vec3(1.0 / 2.2));

                // Crisp neutral hairline dividing left clay half vs right final half in CLAY_SPLIT mode
                if (uSplitActive == 1) {
                    float pxX = uv.x * uViewportW;
                    float divX = uSplitRatio * uViewportW;
                    if (abs(pxX - divX) < 1.6) {
                        col = vec3(0.95, 0.88, 0.70);
                    }
                }
                FragColor = vec4(col, 1.0);
            }
            """;

    private final GpuResourceRegistry globalReg = new GpuResourceRegistry();
    private final GpuResourceRegistry targetReg = new GpuResourceRegistry();
    private final GpuResourceRegistry bloomReg = new GpuResourceRegistry();

    private int quadVao = 0;
    private int extractProg = 0, blurProg = 0, compositeProg = 0;
    private int uExtractTex, uExtractThresh;
    private int uBlurSrc, uBlurDir;
    private int uCompHdr, uCompBloom, uCompExposure, uCompBloomStr, uCompBloomOn;
    private int uCompVolOn, uCompSunUv, uCompSunVis, uCompSunCol;
    private int uCompBlurStr, uCompMotionVel, uCompFlipY;
    private int uCompSplitOn, uCompSplitRatio, uCompViewW, uCompRain, uCompTime;

    private int hdrFbo = 0, hdrTex = 0, hdrDepthRbo = 0;
    private int[] bloomFbo = new int[2];
    private int[] bloomTex = new int[2];
    private int width = 0, height = 0, bloomW = 0, bloomH = 0;
    private boolean initialized = false;
    private boolean hdrFloatSupported = true;

    public boolean isInitialized() {
        return initialized && hdrFbo > 0;
    }

    public boolean isShaderReady() {
        return initialized && extractProg > 0 && blurProg > 0 && compositeProg > 0;
    }

    public int hdrFramebuffer() {
        return hdrFbo;
    }

    public int hdrColorTexture() {
        return hdrTex;
    }

    public int activeResourceCount() {
        return globalReg.activeResourceCount() + targetReg.activeResourceCount() + bloomReg.activeResourceCount();
    }

    public void initShaders(ShaderProgramCache cache, String rendererHint) {
        if (initialized) return;
        quadVao = globalReg.trackVao(glGenVertexArrays());
        extractProg = cache.getOrCompile("rc2_hdr_extract", FULLSCREEN_VS, BRIGHT_EXTRACT_FS, rendererHint, globalReg);
        blurProg = cache.getOrCompile("rc2_hdr_blur", FULLSCREEN_VS, BLUR_FS, rendererHint, globalReg);
        compositeProg = cache.getOrCompile("rc2_hdr_comp", FULLSCREEN_VS, COMPOSITE_FS, rendererHint, globalReg);

        uExtractTex = glGetUniformLocation(extractProg, "uHdrTex");
        uExtractThresh = glGetUniformLocation(extractProg, "uThreshold");
        uBlurSrc = glGetUniformLocation(blurProg, "uSrc");
        uBlurDir = glGetUniformLocation(blurProg, "uDir");

        uCompHdr = glGetUniformLocation(compositeProg, "uHdrTex");
        uCompBloom = glGetUniformLocation(compositeProg, "uBloomTex");
        uCompExposure = glGetUniformLocation(compositeProg, "uExposure");
        uCompBloomStr = glGetUniformLocation(compositeProg, "uBloomStrength");
        uCompBloomOn = glGetUniformLocation(compositeProg, "uBloomEnabled");
        uCompVolOn = glGetUniformLocation(compositeProg, "uVolumetricEnabled");
        uCompSunUv = glGetUniformLocation(compositeProg, "uSunScreenUv");
        uCompSunVis = glGetUniformLocation(compositeProg, "uSunVisibility");
        uCompSunCol = glGetUniformLocation(compositeProg, "uSunColor");
        uCompBlurStr = glGetUniformLocation(compositeProg, "uMotionBlurStrength");
        uCompMotionVel = glGetUniformLocation(compositeProg, "uMotionVel");
        uCompFlipY = glGetUniformLocation(compositeProg, "uFlipY");
        uCompSplitOn = glGetUniformLocation(compositeProg, "uSplitActive");
        uCompSplitRatio = glGetUniformLocation(compositeProg, "uSplitRatio");
        uCompViewW = glGetUniformLocation(compositeProg, "uViewportW");
        uCompRain = glGetUniformLocation(compositeProg, "uRainIntensity");
        uCompTime = glGetUniformLocation(compositeProg, "uTime");
        initialized = true;
    }

    public boolean ensureTargets(int w, int h) {
        return ensureTargets(w, h, true);
    }

    public boolean ensureTargets(int w, int h, boolean needBloom) {
        int nw = Math.max(320, w);
        int nh = Math.max(200, h);
        if (hdrFbo > 0 && nw == width && nh == height) {
            if (needBloom && bloomFbo[0] == 0) {
                allocateBloomTargets(nw, nh);
            } else if (!needBloom && bloomFbo[0] != 0) {
                disposeBloomTargets();
            }
            return true;
        }
        disposeTargets();
        width = nw;
        height = nh;

        glActiveTexture(GL_TEXTURE0);
        hdrTex = targetReg.trackTexture(glGenTextures());
        glBindTexture(GL_TEXTURE_2D, hdrTex);
        int intFmt = hdrFloatSupported ? GL_RGBA16F : GL_RGBA8;
        int type = hdrFloatSupported ? GL_FLOAT : GL_UNSIGNED_BYTE;
        glTexImage2D(GL_TEXTURE_2D, 0, intFmt, width, height, 0, GL_RGBA, type, (ByteBuffer) null);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        hdrDepthRbo = targetReg.trackRenderbuffer(glGenRenderbuffers());
        glBindRenderbuffer(GL_RENDERBUFFER, hdrDepthRbo);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, width, height);

        hdrFbo = targetReg.trackFramebuffer(glGenFramebuffers());
        glBindFramebuffer(GL_FRAMEBUFFER, hdrFbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, hdrTex, 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, hdrDepthRbo);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            if (hdrFloatSupported) {
                hdrFloatSupported = false;
                glBindTexture(GL_TEXTURE_2D, hdrTex);
                glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
            }
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                disposeTargets();
                return false;
            }
        }

        if (needBloom) {
            allocateBloomTargets(width, height);
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        return true;
    }

    private void allocateBloomTargets(int nw, int nh) {
        disposeBloomTargets();
        bloomW = Math.max(160, nw / 2);
        bloomH = Math.max(100, nh / 2);
        glActiveTexture(GL_TEXTURE0);
        for (int i = 0; i < 2; i++) {
            bloomTex[i] = bloomReg.trackTexture(glGenTextures());
            glBindTexture(GL_TEXTURE_2D, bloomTex[i]);
            if (hdrFloatSupported) {
                glTexImage2D(GL_TEXTURE_2D, 0, GL_R11F_G11F_B10F, bloomW, bloomH, 0, GL_RGB, GL_UNSIGNED_INT_10F_11F_11F_REV, (ByteBuffer) null);
            } else {
                glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, bloomW, bloomH, 0, GL_RGBA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
            }
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

            bloomFbo[i] = bloomReg.trackFramebuffer(glGenFramebuffers());
            glBindFramebuffer(GL_FRAMEBUFFER, bloomFbo[i]);
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, bloomTex[i], 0);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                glBindTexture(GL_TEXTURE_2D, bloomTex[i]);
                glTexImage2D(GL_TEXTURE_2D, 0, hdrFloatSupported ? GL_RGBA16F : GL_RGBA8,
                        bloomW, bloomH, 0, GL_RGBA, hdrFloatSupported ? GL_FLOAT : GL_UNSIGNED_BYTE, (ByteBuffer) null);
                if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                    glBindTexture(GL_TEXTURE_2D, bloomTex[i]);
                    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, bloomW, bloomH, 0, GL_RGBA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
                    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                        disposeBloomTargets();
                        glBindFramebuffer(GL_FRAMEBUFFER, 0);
                        return;
                    }
                }
            }
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    private void disposeBloomTargets() {
        bloomFbo[0] = 0; bloomFbo[1] = 0;
        bloomTex[0] = 0; bloomTex[1] = 0;
        bloomW = 0; bloomH = 0;
        bloomReg.disposeAll(
                id -> glDeleteVertexArrays(id),
                id -> glDeleteBuffers(id),
                id -> glDeleteTextures(id),
                id -> glDeleteFramebuffers(id),
                id -> glDeleteRenderbuffers(id),
                id -> glDeleteProgram(id)
        );
    }

    /** Executes bloom extract + 2-pass blur + single-pass ACES composite into {@code dstFbo}. */
    public void renderComposite(
            int dstFbo, int dstW, int dstH,
            float exposure,
            boolean bloomEnabled, float bloomThreshold, float bloomStrength,
            boolean volumetricEnabled, float sunU, float sunV, float sunVisibility, float[] sunColor,
            float motionBlurStrength, float motionVelX, float motionVelY,
            boolean splitActive, float splitRatio,
            float rainIntensity, float timeSec, boolean flipY
    ) {
        if (!isInitialized()) return;
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glBindVertexArray(quadVao);

        boolean runBloom = bloomEnabled && bloomFbo[0] > 0 && bloomFbo[1] > 0;
        if (runBloom) {
            glViewport(0, 0, bloomW, bloomH);
            // Bright extract
            glBindFramebuffer(GL_FRAMEBUFFER, bloomFbo[0]);
            glUseProgram(extractProg);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, hdrTex);
            glUniform1i(uExtractTex, 0);
            glUniform1f(uExtractThresh, bloomThreshold);
            glDrawArrays(GL_TRIANGLES, 0, 3);

            // Separable Gaussian horizontal & vertical blur
            glUseProgram(blurProg);
            glUniform1i(uBlurSrc, 0);

            glBindFramebuffer(GL_FRAMEBUFFER, bloomFbo[1]);
            glBindTexture(GL_TEXTURE_2D, bloomTex[0]);
            glUniform2f(uBlurDir, 1.0f / bloomW, 0.0f);
            glDrawArrays(GL_TRIANGLES, 0, 3);

            glBindFramebuffer(GL_FRAMEBUFFER, bloomFbo[0]);
            glBindTexture(GL_TEXTURE_2D, bloomTex[1]);
            glUniform2f(uBlurDir, 0.0f, 1.0f / bloomH);
            glDrawArrays(GL_TRIANGLES, 0, 3);
        }

        // Composite straight into target PBO framebuffer (hardware Y-flip upright!)
        glViewport(0, 0, dstW, dstH);
        glBindFramebuffer(GL_FRAMEBUFFER, dstFbo);
        glUseProgram(compositeProg);
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, hdrTex);
        glUniform1i(uCompHdr, 0);
        glActiveTexture(GL_TEXTURE1);
        glBindTexture(GL_TEXTURE_2D, runBloom ? bloomTex[0] : 0);
        glUniform1i(uCompBloom, 1);
        glUniform1f(uCompExposure, exposure);
        glUniform1f(uCompBloomStr, bloomStrength);
        glUniform1i(uCompBloomOn, runBloom ? 1 : 0);
        glUniform1i(uCompVolOn, volumetricEnabled ? 1 : 0);
        glUniform2f(uCompSunUv, sunU, sunV);
        glUniform1f(uCompSunVis, sunVisibility);
        glUniform3f(uCompSunCol, sunColor[0], sunColor[1], sunColor[2]);
        glUniform1f(uCompBlurStr, motionBlurStrength);
        glUniform2f(uCompMotionVel, motionVelX, motionVelY);
        glUniform1i(uCompFlipY, flipY ? 1 : 0);
        glUniform1i(uCompSplitOn, splitActive ? 1 : 0);
        glUniform1f(uCompSplitRatio, splitRatio);
        glUniform1f(uCompViewW, dstW);
        glUniform1f(uCompRain, rainIntensity);
        glUniform1f(uCompTime, timeSec);
        glDrawArrays(GL_TRIANGLES, 0, 3);

        glBindVertexArray(0);
        glEnable(GL_CULL_FACE);
        glEnable(GL_DEPTH_TEST);
    }

    private void disposeTargets() {
        disposeBloomTargets();
        hdrFbo = 0; hdrTex = 0; hdrDepthRbo = 0;
        width = 0; height = 0;
        targetReg.disposeAll(
                id -> glDeleteVertexArrays(id),
                id -> glDeleteBuffers(id),
                id -> glDeleteTextures(id),
                id -> glDeleteFramebuffers(id),
                id -> glDeleteRenderbuffers(id),
                id -> glDeleteProgram(id)
        );
    }

    public void dispose() {
        initialized = false;
        disposeTargets();
        quadVao = 0;
        extractProg = 0; blurProg = 0; compositeProg = 0;
        globalReg.disposeAll(
                id -> glDeleteVertexArrays(id),
                id -> glDeleteBuffers(id),
                id -> glDeleteTextures(id),
                id -> glDeleteFramebuffers(id),
                id -> glDeleteRenderbuffers(id),
                id -> glDeleteProgram(id)
        );
    }
}
