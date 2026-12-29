package com.vatan.graphics;

/**
 * True camera-ray Rayleigh/Mie atmospheric sky dome shader source and era-specific sky parameters.
 * Updated for RC2 single-pass HDR ({@code uHdrPipeline}) and Ref #3 clay split-screen support.
 */
public final class AtmosphericSkyPass {

    public record SkyConfig(
            float[] zenithColor,
            float[] midColor,
            float[] horizonColor,
            float[] sunColor,
            float cloudCoverage,
            float cloudDarkness,
            float starIntensity,
            float moonMode // 0 = blazing sun disc, 1 = crisp pale alpine moon
    ) {}

    private AtmosphericSkyPass() {
    }

    public static SkyConfig configForChapter(String chapterId, double crisisLevel, String seasonOverride) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(java.util.Locale.ROOT);
        float c = (float) Math.max(0.0, Math.min(1.0, crisisLevel));
        boolean winter = "WINTER".equalsIgnoreCase(seasonOverride);
        boolean highlands = "HIGHLANDS".equalsIgnoreCase(seasonOverride);
        return switch (ch) {
            case "ch2" -> new SkyConfig(
                    winter ? new float[]{0.09f, 0.16f, 0.30f} : (highlands ? new float[]{0.08f, 0.15f, 0.29f} : new float[]{0.07f, 0.13f, 0.28f}),
                    winter ? new float[]{0.30f, 0.34f, 0.42f} : (highlands ? new float[]{0.29f, 0.30f, 0.38f} : new float[]{0.27f, 0.26f, 0.36f}),
                    winter ? new float[]{0.68f, 0.72f, 0.78f} : (highlands ? new float[]{0.74f, 0.62f, 0.48f} : new float[]{0.86f, 0.56f, 0.34f}),
                    winter ? new float[]{0.94f, 0.94f, 0.96f} : (highlands ? new float[]{0.98f, 0.86f, 0.68f} : new float[]{1.00f, 0.80f, 0.54f}),
                    winter ? 0.58f : (highlands ? 0.52f : 0.46f), winter ? 0.34f : 0.38f, 0.18f, 0.0f);
            case "ch3" -> new SkyConfig(
                    new float[]{0.11f, 0.13f, 0.20f},
                    highlands ? new float[]{0.32f + c * 0.05f, 0.28f, 0.27f} : new float[]{0.34f + c * 0.06f, 0.24f, 0.21f},
                    winter ? new float[]{0.68f + c * 0.04f, 0.64f, 0.60f} : (highlands ? new float[]{0.70f + c * 0.05f, 0.56f, 0.42f} : new float[]{0.78f + c * 0.06f, 0.48f, 0.30f}),
                    new float[]{1.00f, highlands ? 0.78f : 0.72f, highlands ? 0.58f : 0.46f},
                    0.62f, 0.52f, 0.0f, 0.0f);
            case "ch4" -> new SkyConfig(
                    (winter || highlands) ? new float[]{0.22f, 0.31f, 0.44f} : new float[]{0.14f, 0.30f, 0.54f},
                    (winter || highlands) ? new float[]{0.46f, 0.54f, 0.64f} : new float[]{0.42f, 0.54f, 0.66f},
                    (winter || highlands) ? new float[]{0.74f, 0.80f, 0.86f} : new float[]{0.86f, 0.74f, 0.58f},
                    (winter || highlands) ? new float[]{0.98f, 0.96f, 0.92f} : new float[]{1.04f, 0.92f, 0.72f},
                    winter ? 0.68f : (highlands ? 0.58f : 0.40f), (winter || highlands) ? 0.34f : 0.20f, 0.0f, 0.0f);
            case "ch5" -> new SkyConfig(
                    new float[]{0.015f, 0.032f, 0.095f},
                    new float[]{0.042f, 0.092f, 0.195f},
                    new float[]{0.105f, 0.175f, 0.275f},
                    new float[]{0.78f, 0.88f, 1.00f},
                    0.32f, 0.65f, 1.0f, 1.0f);
            default -> new SkyConfig(
                    winter ? new float[]{0.18f, 0.30f, 0.44f} : (highlands ? new float[]{0.16f, 0.30f, 0.49f} : new float[]{0.13f, 0.30f, 0.56f}),
                    winter ? new float[]{0.45f, 0.52f, 0.58f} : (highlands ? new float[]{0.43f, 0.50f, 0.58f} : new float[]{0.42f, 0.50f, 0.58f}),
                    winter ? new float[]{0.78f, 0.80f, 0.82f} : (highlands ? new float[]{0.78f, 0.71f, 0.58f} : new float[]{0.92f, 0.68f, 0.40f}),
                    winter ? new float[]{0.95f, 0.94f, 0.92f} : (highlands ? new float[]{1.00f, 0.89f, 0.70f} : new float[]{1.05f, 0.86f, 0.56f}),
                    winter ? 0.58f : (highlands ? 0.52f : 0.46f), winter ? 0.30f : (highlands ? 0.24f : 0.18f), 0.0f, 0.0f);
        };
    }

    public static final String SKY_VS = """
            #version 330 core
            out vec2 vNdc;
            void main() {
                vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                vNdc = p * 2.0 - 1.0;
                gl_Position = vec4(vNdc, 0.9999, 1.0);
            }
            """;

    public static final String SKY_FS = """
            #version 330 core
            in vec2 vNdc;
            out vec4 FragColor;

            uniform mat4 uInvVP;
            uniform vec3 uCamPos, uSunDir, uSunColor;
            uniform vec3 uTop, uMid, uHor;
            uniform float uTime, uExposure, uCloudCov, uCloudDark, uStarInt, uMoonMode;
            uniform int uHdrPipeline, uRenderMode;
            uniform float uSplitRatio, uViewportW;

            float hash21(vec2 p) {
                p = fract(p * vec2(123.34, 456.21));
                p += dot(p, p + 45.32);
                return fract(p.x * p.y);
            }
            float vnoise(vec2 p) {
                vec2 i = floor(p);
                vec2 f = fract(p);
                vec2 u = f * f * (3.0 - 2.0 * f);
                return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), u.x),
                           mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), u.x), u.y);
            }
            float fbm(vec2 p) {
                float s = 0.0;
                float a = 0.52;
                for (int i = 0; i < 4; i++) {
                    s += a * vnoise(p);
                    p = p * 2.04 + vec2(1.7, 9.2);
                    a *= 0.5;
                }
                return s;
            }
            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }

            void main() {
                bool isClay = (uRenderMode == 1) || (uRenderMode == 4 && (gl_FragCoord.x / max(1.0, uViewportW)) < uSplitRatio);
                if (isClay) {
                    vec3 studio = mix(vec3(0.42, 0.43, 0.45), vec3(0.28, 0.30, 0.33), clamp(vNdc.y * 0.5 + 0.5, 0.0, 1.0));
                    vec3 linC = pow(studio, vec3(2.2));
                    FragColor = vec4(uHdrPipeline == 1 ? linC : pow(aces(linC * uExposure), vec3(1.0 / 2.2)), 1.0);
                    return;
                }

                vec4 worldFar = uInvVP * vec4(vNdc, 1.0, 1.0);
                vec3 rd = normalize(worldFar.xyz / max(0.0001, worldFar.w) - uCamPos);
                vec3 sunDir = normalize(uSunDir);

                float elev = clamp(rd.y, -0.35, 1.0);
                float horBand = smoothstep(-0.08, 0.24, elev);
                float topBand = smoothstep(0.18, 0.85, elev);
                vec3 col = mix(uHor, uMid, horBand);
                col = mix(col, uTop, topBand);

                float sunDot = max(dot(rd, sunDir), 0.0);
                float mieHalo = pow(sunDot, 5.0) * (1.0 - smoothstep(0.10, 0.65, abs(rd.y)));
                col += uSunColor * mieHalo * (uMoonMode > 0.5 ? 0.28 : 0.45);

                if (uMoonMode > 0.5) {
                    float disc = smoothstep(0.9982, 0.9991, sunDot);
                    float halo = pow(sunDot, 28.0) * 0.40;
                    col += uSunColor * (disc * 2.2 + halo);
                } else {
                    float disc = smoothstep(0.9985, 0.9994, sunDot);
                    float halo = pow(sunDot, 42.0) * 0.85;
                    col += uSunColor * (disc * 2.8 + halo);
                }

                if (uStarInt > 0.01 && rd.y > 0.02) {
                    vec2 sUv = rd.xz / (rd.y + 0.16) * 26.0;
                    vec2 cell = floor(sUv);
                    vec2 f = fract(sUv) - 0.5;
                    float rnd = hash21(cell);
                    if (rnd > 0.935) {
                        float d = length(f - (vec2(hash21(cell + 7.1), hash21(cell + 13.7)) - 0.5) * 0.55);
                        float twinkle = 0.65 + 0.35 * sin(uTime * 2.6 + rnd * 90.0);
                        float star = (1.0 - smoothstep(0.01, 0.11, d)) * twinkle * smoothstep(0.02, 0.25, rd.y);
                        col += vec3(0.88, 0.94, 1.0) * star * uStarInt * 1.4;
                    }
                }

                if (rd.y > 0.015) {
                    vec2 cloudUv = rd.xz / (rd.y + 0.22) * 1.35 + vec2(uTime * 0.012, uTime * 0.004);
                    float n = fbm(cloudUv);
                    float cov = smoothstep(1.0 - uCloudCov - 0.18, 1.0 - uCloudCov + 0.26, n);
                    float ridge = fbm(cloudUv * 2.1 + sunDir.xz * 0.35);
                    vec3 cloudLight = mix(uHor * 1.12, uSunColor * 1.15, clamp(pow(sunDot, 2.0) * 0.8 + ridge * 0.3, 0.0, 1.0));
                    vec3 cloudShade = mix(uMid, uTop, 0.45) * (1.0 - uCloudDark * 0.55);
                    vec3 cloudCol = mix(cloudShade, cloudLight, smoothstep(0.25, 0.80, n));
                    float fade = smoothstep(0.015, 0.18, rd.y) * (1.0 - smoothstep(0.75, 0.98, rd.y) * 0.25);
                    col = mix(col, cloudCol, cov * fade * 0.72);
                } else {
                    col = mix(uHor * 0.88, uTop * 0.28, 1.0 - smoothstep(-0.35, -0.02, rd.y));
                }

                vec3 lin = pow(max(col, 0.0001), vec3(2.2));
                if (uHdrPipeline == 1) {
                    FragColor = vec4(lin, 1.0);
                } else {
                    FragColor = vec4(pow(aces(lin * uExposure), vec3(1.0 / 2.2)), 1.0);
                }
            }
            """;
}
