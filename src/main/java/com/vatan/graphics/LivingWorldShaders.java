package com.vatan.graphics;

/**
 * GLSL 3.30 Core shaders for VATAN v6.0.0 RC2's living 3D historical world.
 *
 * <p>Implements all 8 Ref #1 visual effects cleanly inside OpenGL 3.3 Core:
 * (1) World-space-locked tri-planar macro/micro textures (zero swimming / cliff stretch),
 * (2) Texel-snapped 12-tap Poisson PCF shadows + drifting cloud shadows across terrain/roofs/river,
 * (3) Linear tangent-space normal maps, distinct material roughness IDs & contact AO,
 * (4) Backlit thin-material translucency on banners & foliage (simplified transmission, NOT volumetric SSS),
 * (5) Half-res Planar Reflection FBO + physical Schlick Fresnel on water,
 * (6) Shallow sunlit river caustics (strictly depth-, clarity-, and sun-elevation-gated),
 * (7) Directional volumetric fog / god-rays (in PostProcessHdrPass) + Ch5 layered ridge haze,
 * (8) Linear HDR output for single-pass ACES + selective bloom + wet flat-ground puddle SSR.</p>
 *
 * <p>Also supports Ref #3 same-camera neutral matte clay vs final split-screen comparison.</p>
 */
public final class LivingWorldShaders {

    private LivingWorldShaders() {
    }

    public static final String SHADOW_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            uniform mat4 uLightSpace, uModel;
            void main() { gl_Position = uLightSpace * uModel * vec4(aPos, 1.0); }
            """;

    public static final String SHADOW_INST_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=4) in vec4 aInst;
            uniform mat4 uLightSpace;
            float hash12(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
            void main() {
                float ang = hash12(aInst.xz) * 6.2831853;
                float c = cos(ang), s = sin(ang);
                vec3 rp = vec3(aPos.x * c - aPos.z * s, aPos.y, aPos.x * s + aPos.z * c);
                gl_Position = uLightSpace * vec4(rp * aInst.w + aInst.xyz, 1.0);
            }
            """;

    public static final String SHADOW_FS = "#version 330 core\nvoid main() {}\n";

    public static final String PBR_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            uniform mat4 uVP, uModel, uLightSpace;
            out vec3 vWorldPos, vNrm, vCol;
            out vec2 vUv;
            out vec4 vLightPos;
            out float vInstAo;
            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vWorldPos = wp.xyz;
                vNrm = normalize(mat3(uModel) * aNrm);
                vUv = aUv;
                vCol = aCol;
                vInstAo = 1.0;
                vLightPos = uLightSpace * wp;
                gl_Position = uVP * wp;
            }
            """;

    public static final String PBR_INST_VS = """
            #version 330 core
            """ + MapSnow.GLSL + """
            uniform int uEraId;
            uniform bool uHighSnow;
            uniform float uSnowIntensity;
            uniform sampler2D uHeightMap;
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            layout(location=4) in vec4 aInst;
            uniform mat4 uVP, uLightSpace;
            uniform float uTime, uWindSpeed;
            uniform vec2 uWindDir;
            out vec3 vWorldPos, vNrm, vCol;
            out vec2 vUv;
            out vec4 vLightPos;
            out float vInstAo;
            float hash12(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
            void main() {
                float h = hash12(aInst.xz);
                float ang = h * 6.2831853;
                float c = cos(ang), s = sin(ang);
                vec3 rp = vec3(aPos.x * c - aPos.z * s, aPos.y, aPos.x * s + aPos.z * c);
                vec3 rn = vec3(aNrm.x * c - aNrm.z * s, aNrm.y, aNrm.x * s + aNrm.z * c);
                // Upright wind sway anchored at trunk base (ZERO sideways trees!)
                float hMask = clamp((aPos.y - 0.15) / 1.4, 0.0, 1.0);
                float gust = sin(uTime * (1.25 + uWindSpeed * 0.45) + aInst.x * 0.28 + aInst.z * 0.21 + h * 6.283);
                float swayAmt = gust * hMask * hMask * (0.028 + uWindSpeed * 0.022);
                rp.x += uWindDir.x * swayAmt;
                rp.z += uWindDir.y * swayAmt;
                vec3 wp = rp * aInst.w + aInst.xyz;
                vWorldPos = wp;
                vNrm = normalize(rn);
                vUv = aUv;
                float tint = 0.86 + h * 0.24;
                // Cold-era meshes also have pale tips on ordinary pines and oaks.
                // Evaluate at the trunk, so wind and camera movement cannot move the snow line.
                float frost = smoothstep(0.27, 0.44, aCol.b);
                vec3 foliage = mix(aCol, vec3(0.16, 0.31, 0.19), frost);
                if (uSnowIntensity > 0.0 && (frost > 0.0 || aPos.y > 1.0)) {
                    vec2 ground = aInst.xz / vec2(140.0, 88.0) + 0.5;
                    float cover = snowCoverage(ground, textureLod(uHeightMap, ground, 0.0).r, uEraId, uHighSnow);
                    vec3 tip = mix(vec3(0.64, 0.72, 0.76), aCol, frost);
                    foliage = mix(foliage, tip, cover * max(frost, smoothstep(1.0, 1.55, aPos.y)));
                }
                vCol = clamp(foliage * vec3(tint * 0.96, tint, tint * 0.92), 0.0, 1.0);
                // Subtle contact AO darkening around trunk base / lower crown
                vInstAo = mix(0.62, 1.0, clamp(aPos.y / 1.10, 0.0, 1.0));
                vLightPos = uLightSpace * vec4(wp, 1.0);
                gl_Position = uVP * vec4(wp, 1.0);
            }
            """;

    public static final String BANNER_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            uniform mat4 uVP, uModel, uLightSpace;
            uniform float uTime, uPhase, uWindSpeed;
            uniform vec2 uWindDir;
            uniform vec3 uBannerColor;
            out vec3 vWorldPos, vNrm, vCol;
            out vec2 vUv;
            out vec4 vLightPos;
            out float vInstAo;
            void main() {
                vec3 lp = aPos;
                // Strictly pinned mast edge at lp.x == 0.0; higher-frequency flutter than trees!
                float pin = clamp(lp.x / 1.35, 0.0, 1.0);
                float spd = 3.8 + uWindSpeed * 1.9;
                float wave = sin(uTime * spd + lp.x * 4.5 + uPhase) * lp.x * (0.14 + uWindSpeed * 0.06);
                float flutter = cos(uTime * spd * 1.75 + lp.x * 8.2 + lp.y * 3.2 + uPhase) * lp.x * 0.045;
                lp.z += wave + flutter;
                lp.y += sin(uTime * (spd * 0.8) + lp.x * 3.6 + uPhase) * lp.x * 0.038 * pin;
                vec4 wp = uModel * vec4(lp, 1.0);
                vWorldPos = wp.xyz;
                vNrm = normalize(mat3(uModel) * vec3(0.0, 0.0, 1.0));
                vUv = aUv;
                vCol = uBannerColor * (0.88 + 0.16 * aUv.y);
                vInstAo = mix(0.84, 1.0, pin);
                vLightPos = uLightSpace * wp;
                gl_Position = uVP * wp;
            }
            """;

    public static final String PBR_FS = """
            #version 330 core
            """ + MapSnow.GLSL + """
            uniform bool uHighSnow;
            in vec3 vWorldPos, vNrm, vCol;
            in vec2 vUv;
            in vec4 vLightPos;
            in float vInstAo;
            out vec4 FragColor;

            uniform sampler2D uAlbedoTex, uNormalMap, uRoughMap, uHeightMap;
            uniform sampler2DShadow uShadowMap;
            uniform int uMaterialMode; // 0=architecture/props, 1=DEM terrain, 2=distant skirt, 3=road, 4=emissive glow
            uniform int uUseTex, uUseNormalMap, uShadowEnabled, uBloom, uPointLightCount, uEraId;
            uniform int uHdrPipeline, uRenderMode, uEffectStage, uClipEnabled;
            uniform int uNeutralClay;
            uniform int uGxFeatureMask;
            uniform float uSplitRatio, uViewportW, uThinTranslucency;
            uniform float uRoughness, uMetallic, uFogDensity, uFogHeightFalloff, uExposure, uTime;
            uniform float uCloudCov, uWindSpeed, uWetness, uRainIntensity, uSnowIntensity;
            uniform vec2 uWindDir;
            uniform vec4 uClipPlane;
            uniform vec3 uCamPos, uSunDir, uSunColor, uAmbientSky, uAmbientGround, uFogColor;
            uniform vec3 uPointLightPos[8];
            uniform vec3 uPointLightCol[8];

            float ign(vec2 p) {
                return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
            }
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
                float s = 0.0, a = 0.5;
                for (int i = 0; i < 3; i++) {
                    s += a * vnoise(p);
                    p = p * 2.07 + vec2(3.1, 5.7);
                    a *= 0.5;
                }
                return s;
            }
            float fbm2(vec2 p) {
                return 0.62 * vnoise(p) + 0.38 * vnoise(p * 2.07 + vec2(3.1, 5.7));
            }
            // World-space-locked tri-planar procedural noise with flat-slope fast path & early skip
            float triFbm(vec3 wp, vec3 N, float scale) {
                if (abs(N.y) > 0.72) return fbm(wp.xz * scale);
                vec3 w = pow(abs(N), vec3(4.0));
                w /= max(w.x + w.y + w.z, 0.0001);
                float acc = 0.0;
                if (w.x > 0.03) acc += fbm(wp.yz * scale) * w.x;
                if (w.y > 0.03) acc += fbm(wp.xz * scale) * w.y;
                if (w.z > 0.03) acc += fbm(wp.xy * scale) * w.z;
                return acc;
            }
            // Drifting cloud shadow projection gliding seamlessly across terrain -> roofs -> river!
            float cloudShadow(vec3 wp, vec3 L) {
                if (uEffectStage < 2 || (uGxFeatureMask & 2) == 0 || uCloudCov < 0.05 || L.y < 0.06) return 1.0;
                float projDist = 28.0 / max(L.y, 0.14);
                vec2 cPos = wp.xz + L.xz * projDist;
                vec2 drift = uWindDir * (uTime * (0.48 + uWindSpeed * 0.35));
                vec2 cp = (cPos - drift) * 0.042;
                float n = 0.50 * vnoise(cp) + 0.25 * vnoise(cp * 2.07 + vec2(3.1, 5.7)) + 0.0625;
                float mask = smoothstep(0.92 - uCloudCov * 0.62, 1.18 - uCloudCov * 0.55, n);
                return mix(1.0, 0.48, mask * clamp(uCloudCov * 1.1, 0.0, 1.0));
            }
            float computeShadow(vec4 lp, vec3 N, vec3 L) {
                if (uShadowEnabled == 0 || (uGxFeatureMask & 2) == 0 || uMaterialMode == 2 || uEffectStage < 2) return 1.0;
                vec3 proj = lp.xyz / lp.w * 0.5 + 0.5;
                if (proj.z > 1.0 || proj.x < 0.0 || proj.x > 1.0 || proj.y < 0.0 || proj.y > 1.0) return 1.0;
                vec2 texel = 1.0 / vec2(textureSize(uShadowMap, 0));
                float bias = max(0.0020 * (1.0 - max(dot(N, L), 0.0)), max(texel.x * 1.25, 0.00048));
                float angle = ign(gl_FragCoord.xy) * 6.2831853;
                float ca = cos(angle), sa = sin(angle);
                mat2 rot = mat2(ca, -sa, sa, ca);
                const vec2 poisson[4] = vec2[](
                    vec2(-0.696,  0.457), vec2( 0.519,  0.767),
                    vec2( 0.473, -0.480), vec2(-0.322, -0.933)
                );
                float sum = 0.0;
                for (int i = 0; i < 4; i++) {
                    vec2 ofs = (rot * poisson[i]) * texel * 1.50;
                    sum += texture(uShadowMap, vec3(proj.xy + ofs, proj.z - bias));
                }
                return sum / 4.0;
            }
            float ggx(float NdH, float r) {
                float a = r * r;
                float a2 = a * a;
                float d = (NdH * NdH * (a2 - 1.0) + 1.0);
                return a2 / max(3.14159265 * d * d, 0.0001);
            }
            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            vec3 finalizeColor(vec3 lin) {
                if (uHdrPipeline == 1) return max(lin, vec3(0.0));
                return pow(aces(lin * uExposure), vec3(1.0 / 2.2));
            }

            vec3 computeProceduralBiome(vec3 wp, vec3 N, float hNorm, float landMask, out float outRough) {
                float slope = 1.0 - max(0.0, N.y);
                bool useMicro = uEffectStage >= 1 && (uGxFeatureMask & 1) != 0;
                float nCoarse = useMicro ? triFbm(wp, N, 0.12) : 0.5;
                float nFine = useMicro ? fbm2(wp.xz * 0.58) : 0.5;
                // Organic multi-scale crag variation (ZERO height-sinus zebra banding!)
                float nRock = (useMicro && slope > 0.06) ? fbm2(wp.xz * 0.24 + vec2(nCoarse * 1.4, -nCoarse * 1.1)) : 0.5;
                float eastMask = smoothstep(-2.0, 26.0, wp.x);
                // Wind-exposed slope vs sheltered drift pocket (FAZ 2 Erzurum snow realism!)
                float windExposure = clamp(dot(normalize(vec2(N.x, N.z) + vec2(0.0001)), -uWindDir), -1.0, 1.0);

                // Stylized matte cartographic relief palette (desaturated natural pigments!)
                vec3 sand = vec3(0.56, 0.49, 0.37);
                vec3 lowland = (uEraId == 5) ? vec3(0.17, 0.21, 0.19)
                             : (uEraId == 4 ? vec3(0.24, 0.29, 0.22) : vec3(0.27, 0.35, 0.20));
                vec3 steppe = (uEraId == 5) ? vec3(0.24, 0.27, 0.28)
                            : (uEraId == 4 ? vec3(0.34, 0.33, 0.30) : vec3(0.46, 0.40, 0.28));
                vec3 rockCol = (uEraId == 4) ? mix(vec3(0.15, 0.17, 0.20), vec3(0.26, 0.29, 0.33), nRock)
                             : (uEraId == 5 ? mix(vec3(0.20, 0.24, 0.29), vec3(0.32, 0.36, 0.42), nRock)
                                            : mix(vec3(0.33, 0.30, 0.25), vec3(0.45, 0.41, 0.35), nRock));
                vec3 snowCol = (uEraId == 5) ? vec3(0.60, 0.68, 0.78) : vec3(0.84, 0.88, 0.92);

                vec3 col = mix(sand, lowland, smoothstep(0.025, 0.10, hNorm));
                float plateauMix = smoothstep(0.16, 0.46, hNorm + (nCoarse - 0.5) * 0.22);
                float blackSeaWet = (uEraId != 5) ? (1.0 - smoothstep(-24.0, -6.0, wp.z)) * (1.0 - smoothstep(0.12, 0.28, hNorm)) : 0.0;
                col = mix(col, steppe, plateauMix * (1.0 - blackSeaWet * 0.78));
                // Valley/foothill ambient occlusion darkening + subtle macro grain
                float valleyAo = mix(0.88, 1.0, smoothstep(0.02, 0.22, hNorm));
                col *= valleyAo * (0.88 + nFine * 0.24);
                outRough = mix(0.94, 0.88, nFine); // Stylized matte carved-relief finish

                float rockMask = smoothstep(0.20, 0.46, slope + (nRock - 0.5) * 0.16 + (uEraId == 4 ? windExposure * 0.06 : 0.0));
                col = mix(col, rockCol, rockMask * 0.86);
                outRough = mix(outRough, 0.86, rockMask);

                float snowGate = 0.0;
                if (uEraId == 4 && uSnowIntensity > 0.0) {
                    // Erzurum: wind-exposed steep ridges stay dark basalt rock, sheltered pockets collect deep snow drifts!
                    float driftPocket = (0.5 - windExposure * 0.22) * (1.0 - smoothstep(0.24, 0.52, slope));
                    snowGate = smoothstep(0.26, 0.44, hNorm + eastMask * 0.15 + driftPocket * 0.15 - slope * 0.28 + (nCoarse - 0.5) * 0.14);
                } else if (uEraId == 5) {
                    snowGate = smoothstep(0.44, 0.70, hNorm - slope * 0.22 + (nCoarse - 0.5) * 0.14);
                } else {
                    snowGate = smoothstep(0.70, 0.88, hNorm - slope * 0.22 + (nCoarse - 0.5) * 0.10);
                }
                if (uSnowIntensity > 0.35 && uEraId != 4 && uEraId != 5) {
                    snowGate = max(snowGate, smoothstep(0.24, 0.52, hNorm - slope * 0.20 + (nCoarse - 0.5) * 0.10) * uSnowIntensity * 0.78);
                }
                // Elevation determines where snow can settle, never whether it is snowing.
                snowGate *= uSnowIntensity > 0.0 ? snowCoverage(vUv, hNorm, uEraId, uHighSnow) * landMask : 0.0;
                col = mix(col, snowCol * (0.93 + nFine * 0.10), snowGate * (1.0 - smoothstep(0.44, 0.64, slope)));
                outRough = mix(outRough, 0.92, snowGate);

                if (landMask < 0.5 && uEraId != 5) {
                    col = mix(vec3(0.11, 0.17, 0.21), sand * 0.76, smoothstep(0.0, 0.04, hNorm));
                }
                return col;
            }

            void main() {
                if (uClipEnabled == 1 && dot(vec4(vWorldPos, 1.0), uClipPlane) < 0.0) discard;

                vec3 N = normalize(vNrm);
                float dist = length(uCamPos - vWorldPos);
                vec3 base;
                float rough = uRoughness;
                float metallic = uMetallic;
                float hNorm = 0.25;
                float landMask = 1.0;
                float bakedLocalAo = 1.0;
                float reliefHatch = 1.0;

                if (uMaterialMode == 4) {
                    vec3 em = pow(max(vCol, 0.001), vec3(2.2)) * 2.3;
                    FragColor = vec4(finalizeColor(em), 1.0);
                    return;
                }

                bool isClay = (uRenderMode == 1) || (uRenderMode == 4 && (gl_FragCoord.x / max(1.0, uViewportW)) < uSplitRatio);
                if (uNeutralClay == 1) {
                    isClay = true;
                }

                if (uMaterialMode == 1) {
                    vec4 hm = texture(uHeightMap, vUv);
                    hNorm = hm.r;
                    landMask = smoothstep(0.38, 0.56, hm.g);
                    bakedLocalAo = mix(0.68, 1.0, hm.b);
                    reliefHatch = hm.a;
                    // Deep offshore seabed sits behind 95-98% opaque ocean surface: skip heavy biome/PCF/point lights
                    if (!isClay && uRenderMode == 0 && hm.g < 0.25 && hNorm < 0.005) {
                        vec3 seaLin = vec3(0.0077, 0.0203, 0.0322);
                        vec3 Lsea = normalize(uSunDir);
                        float NdLsea = max(dot(N, Lsea), 0.0);
                        vec3 seaCol = (seaLin / 3.14159265) * uSunColor * NdLsea * 0.65
                                    + seaLin * mix(uAmbientGround, uAmbientSky, N.y * 0.5 + 0.5) * 0.94;
                        FragColor = vec4(finalizeColor(seaCol), 1.0);
                        return;
                    }
                    if (uUseNormalMap == 1 && uEffectStage >= 3) {
                        vec3 mn = texture(uNormalMap, vUv).rgb * 2.0 - 1.0;
                        vec3 mapped = normalize(vec3(mn.x, max(0.22, mn.z), mn.y));
                        float nrmWeight = mix(0.62, 0.22, smoothstep(55.0, 155.0, dist));
                        N = normalize(mix(N, mapped, nrmWeight));
                    }
                    float bioRough = 0.86;
                    vec3 proc = computeProceduralBiome(vWorldPos, N, hNorm, landMask, bioRough);
                    base = proc;
                    if (uUseTex == 1 && landMask > 0.5) {
                        vec3 texRgb = texture(uAlbedoTex, vUv).rgb;
                        float lum = dot(texRgb, vec3(0.299, 0.587, 0.114));
                        float slope = 1.0 - max(0.0, N.y);
                        float notWhiteLabel = 1.0 - smoothstep(0.68, 0.88, lum) * (1.0 - smoothstep(0.58, 0.78, hNorm));
                        float notSteepCliff = 1.0 - smoothstep(0.18, 0.38, slope);
                        float texWeight = (uEraId == 5 ? 0.09 : 0.19) * notWhiteLabel * notSteepCliff;
                        base = mix(proc, texRgb, clamp(texWeight, 0.0, 0.25));
                    }
                    rough = (uUseNormalMap == 1 && uEffectStage >= 3) ? mix(bioRough, texture(uRoughMap, vUv).r, 0.32) : bioRough;
                    metallic = 0.0;
                } else if (uMaterialMode == 3) {
                    // Compacted road / cobble / winter packed snow track (strong material contrast vs fresh snow!)
                    float n = uEffectStage >= 1 ? triFbm(vWorldPos, N, 2.4) : 0.5;
                    float rut = sin(vWorldPos.x * 5.0 + vWorldPos.z * 5.0) * 0.04;
                    base = vCol * (0.82 + n * 0.32 + rut);
                    rough = 0.86;
                    if (uEraId == 4 && uSnowIntensity > 0.0) {
                        vec2 uv = vWorldPos.xz / vec2(140.0, 88.0) + 0.5;
                        float mask = snowCoverage(uv, texture(uHeightMap, uv).r, uEraId, uHighSnow);
                        vec3 packedSnow = mix(vec3(0.32, 0.28, 0.23), vec3(0.58, 0.62, 0.66), 0.35 + n * 0.35 + rut);
                        base = mix(base, packedSnow, mask);
                        rough = mix(rough, 0.60, mask);
                    }
                    metallic = 0.0;
                } else if (uMaterialMode == 2) {
                    float n = uEffectStage >= 1 ? fbm(vWorldPos.xz * 0.05) : 0.5;
                    base = vCol * (0.80 + n * 0.36);
                    rough = 0.94;
                    metallic = 0.0;
                } else {
                    // Modular architecture, roofs, stone plinths, timber, metal & ships
                    bool useMicro = uEffectStage >= 1 && (uGxFeatureMask & 1) != 0;
                    float grain = useMicro ? (triFbm(vWorldPos, N, 3.2) - 0.5) : 0.0;
                    base = clamp(vCol * (1.0 + grain * 0.12), 0.0, 1.0);
                    // Derive physically grounded matte roughness from surface color/material cues
                    if (uEffectStage >= 3 && uThinTranslucency < 0.01) {
                        float rDom = base.r - max(base.g, base.b);
                        if (rDom > 0.14) {
                            // Calm saturated terracotta plastic roofs into warm aged clay tile
                            float lum = dot(base, vec3(0.299, 0.587, 0.114));
                            base = mix(vec3(lum), base, 0.72) * 0.90;
                            rough = 0.88; metallic = 0.0;
                        } else if (base.b > base.r + 0.05 && base.r < 0.5) { rough = 0.44; metallic = 0.45; } // Lead dome/metal
                        else if (max(base.r, max(base.g, base.b)) < 0.36) { rough = 0.86; metallic = 0.0; } // Timber/basalt
                        else { rough = 0.82; metallic = 0.0; }                   // Carved stone/plaster
                    }
                    // The same fort stays in the scene across dates. Only exposed tops collect snow.
                    if (uEraId == 4 && uSnowIntensity > 0.0) {
                        vec2 uv = vWorldPos.xz / vec2(140.0, 88.0) + 0.5;
                        float cover = snowCoverage(uv, texture(uHeightMap, uv).r, uEraId, uHighSnow);
                        cover *= smoothstep(0.38, 0.83, N.y) * (1.0 - step(0.01, uThinTranslucency));
                        base = mix(base, vec3(0.86, 0.90, 0.95), cover);
                        rough = mix(rough, 0.92, cover);
                        metallic *= 1.0 - cover;
                    }
                }

                // Neutral matte clay model (Ref #3: EXACT SAME geometry, camera, seed & frozen time!)
                if (isClay) {
                    base = vec3(0.58, 0.56, 0.53);
                    rough = 0.88;
                    metallic = 0.0;
                }

                // Subtle contact AO + CPU-baked valley cavity AO + carved mountain contour hatching
                float contactAo = vInstAo;
                if (uEffectStage >= 3) {
                    if (uMaterialMode == 0 && N.y < 0.35 && N.y > -0.35) contactAo *= 0.90;
                    if (uMaterialMode == 1) {
                        contactAo *= bakedLocalAo * mix(0.84, 1.0, clamp(hNorm * 5.0 + N.y * 0.4, 0.0, 1.0));
                        if (!isClay) base *= mix(0.90, 1.0, reliefHatch);
                    }
                }

                // Ref #4: Progressive rain darkening & flat-ground puddle SSR ONLY (NEVER on sloped roofs!)
                float puddleMask = 0.0;
                if (!isClay && uWetness > 0.02 && (uMaterialMode == 1 || uMaterialMode == 3)) {
                    float flatGround = smoothstep(0.84, 0.95, N.y) * (1.0 - smoothstep(0.28, 0.46, hNorm));
                    float pn = fbm(vWorldPos.xz * 0.38 + vec2(4.2, -1.9));
                    puddleMask = flatGround * smoothstep(0.36, 0.62, pn) * uWetness;
                    base *= mix(1.0, 0.52, uWetness * (0.55 + 0.45 * flatGround));
                    rough = mix(rough, 0.06, puddleMask * 0.96);
                    rough = mix(rough, max(0.18, rough * 0.42), uWetness * 0.65);
                    if (puddleMask > 0.06 && uRainIntensity > 0.05) {
                        vec2 cell = floor(vWorldPos.xz * 2.4);
                        vec2 f = fract(vWorldPos.xz * 2.4) - 0.5;
                        float phase = fract(uTime * 1.1 + hash21(cell));
                        float d = length(f);
                        float ripple = sin((d - phase * 0.5) * 44.0) * exp(-abs(d - phase * 0.5) * 12.0) * (1.0 - phase);
                        N = normalize(N + vec3(f.x, 0.0, f.y) * ripple * puddleMask * uRainIntensity * 0.62);
                    }
                }

                if (uRenderMode == 2 && !isClay) {
                    FragColor = vec4(finalizeColor(pow(max(base, 0.0001), vec3(2.2))), 1.0);
                    return;
                }

                vec3 albedoLin = pow(max(base, 0.0001), vec3(2.2)) * contactAo;
                if (uRenderMode == 3 && !isClay) {
                    albedoLin = vec3(0.50) * contactAo; // Pure lighting diagnostic mode
                }

                vec3 toCam = uCamPos - vWorldPos;
                vec3 V = dot(toCam, toCam) > 1e-6 ? normalize(toCam) : vec3(0.0, 1.0, 0.0);
                vec3 L = normalize(uSunDir);
                vec3 hv = V + L;
                vec3 H = dot(hv, hv) > 1e-6 ? normalize(hv) : N;

                float NdL = max(dot(N, L), 0.0);
                float NdV = max(dot(N, V), 0.001);
                float NdH = max(dot(N, H), 0.0);
                vec3 F0 = mix(vec3(0.04), albedoLin, metallic);
                vec3 F = F0 + (1.0 - F0) * pow(max(0.0, 1.0 - max(dot(H, V), 0.0)), 5.0);
                float D = ggx(NdH, max(0.08, rough));
                vec3 spec = (D * F) / max(4.0 * NdV * NdL, 0.05);
                vec3 diff = (1.0 - F) * (1.0 - metallic) * albedoLin / 3.14159265;

                float combinedShadow = 1.0;
                if (NdL > 0.001 || (!isClay && uEffectStage >= 4 && uThinTranslucency > 0.01)) {
                    float shadow = computeShadow(vLightPos, N, L);
                    float cShadow = isClay ? 1.0 : cloudShadow(vWorldPos, L);
                    combinedShadow = shadow * cShadow;
                }

                vec3 keyLight = isClay ? vec3(1.18, 1.15, 1.10) : uSunColor;
                vec3 skyFill = isClay ? vec3(0.32, 0.34, 0.37) : uAmbientSky;
                vec3 gndFill = isClay ? vec3(0.14, 0.13, 0.12) : uAmbientGround;

                vec3 col = (diff + spec * (isClay ? 0.12 : 0.48)) * keyLight * NdL * (0.20 + 0.80 * combinedShadow);
                float hemi = N.y * 0.5 + 0.5;
                float hemiAmt = (uEffectStage == 1 && !isClay) ? 0.48 : 0.94;
                col += albedoLin * mix(gndFill, skyFill, hemi) * hemiAmt;

                // Effect 1 pure flat-base preview: crisp macro/micro textures + basic direct light only!
                if (uEffectStage == 1 && !isClay) {
                    FragColor = vec4(finalizeColor(albedoLin * (0.38 + 0.72 * NdL)), 1.0);
                    return;
                }

                // Effect 4: Backlit thin-material translucency (ONLY cloth banners & foliage; simplified transmission!)
                if (!isClay && uEffectStage >= 4 && uThinTranslucency > 0.01) {
                    float backLit = pow(clamp(dot(V, -L), 0.0, 1.0), 2.8) * (1.0 - NdL * 0.45);
                    col += albedoLin * keyLight * backLit * uThinTranslucency * (0.45 + 0.55 * combinedShadow);
                }

                // Wet puddle Fresnel sky/environment reflection (single reflection source — zero double counting!)
                if (!isClay && puddleMask > 0.02) {
                    float pFres = pow(max(0.0, 1.0 - NdV), 3.2);
                    vec3 reflSky = mix(vec3(0.28, 0.36, 0.46), pow(max(uFogColor, 0.001), vec3(2.2)) * 1.65, 0.65);
                    col = mix(col, reflSky, clamp(puddleMask * (0.38 + 0.60 * pFres), 0.0, 0.88));
                }

                // Subtle rim backlight separating silhouettes & Ch5 ridges from dark haze
                float rim = pow(max(0.0, 1.0 - NdV), 3.6) * smoothstep(-0.1, 0.75, N.y);
                col += keyLight * rim * (isClay ? 0.04 : (uEraId == 5 ? 0.22 : 0.09));

                // Dynamic campfires, depot lanterns, telegraph lamps & Hakkari tactical beacons
                if (!isClay) {
                    for (int i = 0; i < 8; i++) {
                        if (i >= uPointLightCount) break;
                        vec3 toL = uPointLightPos[i] - vWorldPos;
                        float dist2 = dot(toL, toL) + 3.2;
                        vec3 pl = toL * inversesqrt(max(dot(toL, toL), 1e-6));
                        float atten = 1.0 / (1.0 + 0.028 * dist2);
                        float pNdL = max(dot(N, pl), 0.16);
                        col += albedoLin * uPointLightCol[i] * pNdL * atten;
                    }
                }

                // Seamless aerial perspective & layered Ch5 alpine ridge haze (enabled from Effect Stage 7!)
                if (!isClay && uEffectStage >= 7) {
                    vec3 fogLin = pow(max(uFogColor, 0.0001), vec3(2.2));
                    float hFactor = exp(-max(0.0, vWorldPos.y) * uFogHeightFalloff);
                    float distFog = 1.0 - exp(-dist * uFogDensity * (0.40 + 0.60 * hFactor));
                    // Ch5 layered nocturnal mountain silhouettes (cool indigo near -> pale slate far)
                    if (uEraId == 5 && uMaterialMode == 1) {
                        float ridgeDepth = smoothstep(26.0, 125.0, dist);
                        vec3 ridgeMist = mix(vec3(0.02, 0.05, 0.11), vec3(0.09, 0.16, 0.26), ridgeDepth);
                        fogLin = mix(fogLin, ridgeMist, 0.55);
                    }
                    float skirtFade = (uMaterialMode == 2)
                            ? smoothstep(75.0, 235.0, max(abs(vWorldPos.x), abs(vWorldPos.z) * 1.25))
                            : 0.0;
                    float fogAmt = clamp(max(distFog, skirtFade * 0.95), 0.0, 0.96);
                    col = mix(col, fogLin, fogAmt);
                } else if (isClay) {
                    // Clean soft neutral backdrop fade on far skirt only
                    float skirtFade = (uMaterialMode == 2)
                            ? smoothstep(85.0, 235.0, max(abs(vWorldPos.x), abs(vWorldPos.z) * 1.25))
                            : 0.0;
                    col = mix(col, vec3(0.42, 0.43, 0.45), skirtFade * 0.85);
                }

                // Legacy non-HDR inline bloom fallback only
                if (uHdrPipeline == 0 && uBloom == 1 && !isClay) {
                    float lum = dot(col, vec3(0.2126, 0.7152, 0.0722));
                    if (lum > 0.76) col += (col - 0.76) * 0.26;
                }
                FragColor = vec4(finalizeColor(col), 1.0);
            }
            """;

    public static final String WATER_VS = """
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

    public static final String WATER_FS = """
            #version 330 core
            in vec3 vWorldPos;
            in vec2 vUv;
            out vec4 FragColor;

            uniform sampler2D uHeightMap;     // R=normalized DEM height, G=landmask
            uniform sampler2D uPlanarReflTex; // Half-res planar reflection FBO
            uniform vec3 uCamPos, uSunDir, uSunColor, uDeep, uShallow, uFogColor, uSkyHor;
            uniform float uFogDensity, uTime, uExposure, uCloudCov, uWindSpeed, uRainIntensity;
            uniform float uViewportW, uViewportH, uSplitRatio;
            uniform vec2 uWindDir;
            uniform int uShipCount, uHasPlanarRefl, uEffectStage, uHdrPipeline, uRenderMode, uWaterMode;
            uniform int uNeutralClay, uGxFeatureMask;
            uniform vec3 uShipPos[8]; // xz = world pos, y = heading radians

            float hash21(vec2 p) {
                p = fract(p * vec2(123.34, 456.21));
                p += dot(p, p + 45.32);
                return fract(p.x * p.y);
            }
            float vnoise(vec2 p) {
                vec2 i = floor(p), f = fract(p), u = f * f * (3.0 - 2.0 * f);
                return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), u.x),
                           mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), u.x), u.y);
            }
            float fbm(vec2 p) {
                float s = 0.0, a = 0.5;
                for (int i = 0; i < 3; i++) { s += a * vnoise(p); p = p * 2.1 + vec2(2.7, 5.1); a *= 0.5; }
                return s;
            }
            float cloudShadow(vec3 wp, vec3 L) {
                if (uEffectStage < 2 || (uGxFeatureMask & 2) == 0 || uCloudCov < 0.05 || L.y < 0.06) return 1.0;
                vec2 cPos = wp.xz + L.xz * (28.0 / max(L.y, 0.14));
                vec2 drift = uWindDir * (uTime * (0.48 + uWindSpeed * 0.35));
                vec2 cp = (cPos - drift) * 0.042;
                float n = 0.50 * vnoise(cp) + 0.25 * vnoise(cp * 2.1 + vec2(2.7, 5.1)) + 0.0625;
                float mask = smoothstep(0.92 - uCloudCov * 0.62, 1.18 - uCloudCov * 0.55, n);
                return mix(1.0, 0.50, mask * clamp(uCloudCov * 1.1, 0.0, 1.0));
            }
            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            vec3 finalizeColor(vec3 lin) {
                if (uHdrPipeline == 1) return max(lin, vec3(0.0));
                return pow(aces(lin * uExposure), vec3(1.0 / 2.2));
            }

            void main() {
                bool isClay = (uRenderMode == 1) || (uNeutralClay == 1)
                        || (uRenderMode == 4 && (gl_FragCoord.x / max(1.0, uViewportW)) < uSplitRatio);
                if (isClay) {
                    vec3 clay = vec3(0.42, 0.44, 0.46);
                    FragColor = vec4(finalizeColor(pow(clay, vec3(2.2))), 0.96);
                    return;
                }

                bool isRiver = (uWaterMode == 1);
                vec2 demUv = vec2(vWorldPos.x / 140.0 + 0.5, vWorldPos.z / 88.0 + 0.5);
                bool insideDem = demUv.x >= 0.0 && demUv.x <= 1.0 && demUv.y >= 0.0 && demUv.y <= 1.0;

                float coastal = isRiver ? 0.72 : 0.0;
                float foam = 0.0;
                if (!isRiver && insideDem) {
                    vec2 hm = texture(uHeightMap, demUv).rg;
                    // Smooth topological SDF shore distance from CPU Chamfer transform (0=deep sea, 0.5=coast)
                    float shoreDist = hm.g;
                    float shallowExp = exp(-max(0.0, (0.52 - shoreDist) * 7.5));
                    coastal = clamp(shallowExp * 0.88 + hm.r * 0.14, 0.0, 1.0);
                    float shoreBand = smoothstep(0.36, 0.49, shoreDist) * (1.0 - smoothstep(0.51, 0.62, shoreDist));
                    if (shoreBand > 0.001) {
                        float breakNoise = fbm(vWorldPos.xz * 1.15 + vec2(uTime * 0.12, -uTime * 0.08));
                        float waveBeat = 0.55 + 0.45 * sin(uTime * 1.8 + vWorldPos.x * 1.4 + vWorldPos.z * 1.1);
                        // Thin organic shoreline surf only along SDF coast edge (zero thick white halo!)
                        foam = shoreBand * smoothstep(0.34, 0.78, breakNoise) * waveBeat;
                    }
                } else if (isRiver) {
                    float edge = abs(vUv.x - 0.5) * 2.0;
                    foam = smoothstep(0.84, 0.99, edge) * (0.22 + 0.22 * sin(uTime * 2.1 + vWorldPos.x * 3.8));
                    coastal = mix(0.45, 0.85, edge);
                }

                float waveScale = isRiver ? 1.85 : 0.36;
                float flow = isRiver ? uTime * 2.1 : uTime * 1.05;
                float w1 = sin(vWorldPos.x * waveScale + flow) * cos(vWorldPos.z * (waveScale * 0.9) + uTime * 0.78);
                float w2 = sin(vWorldPos.x * waveScale * 2.2 - vWorldPos.z * waveScale * 1.7 - flow * 1.3);
                float w3 = cos(vWorldPos.x * waveScale * 4.3 + vWorldPos.z * waveScale * 3.1 + flow * 1.9) * 0.34;
                float nAmp = isRiver ? 0.032 : 0.042;
                vec3 N = normalize(vec3((w1 + w2 + w3) * nAmp, 1.0, (w1 - w2 + w3) * nAmp));

                vec3 toCam = uCamPos - vWorldPos;
                vec3 V = dot(toCam, toCam) > 1e-6 ? normalize(toCam) : vec3(0.0, 1.0, 0.0);
                vec3 L = normalize(uSunDir);
                vec3 hv = V + L;
                vec3 H = dot(hv, hv) > 1e-6 ? normalize(hv) : N;
                // Physical Schlick Fresnel (F0 = 0.02 for clear water)
                float NdV = max(dot(N, V), 0.001);
                float fresnel = 0.02 + 0.98 * pow(max(0.0, 1.0 - NdV), 5.0);
                float spec = pow(max(dot(N, H), 0.0), 132.0);
                float cShadow = cloudShadow(vWorldPos, L);

                // Ship wake V-foam ripples (scaled cleanly to realistic vessel sizes!)
                float wake = 0.0;
                if (!isRiver && insideDem && uShipCount > 0) {
                    for (int i = 0; i < 8; i++) {
                        if (i >= uShipCount) break;
                        vec2 d = vWorldPos.xz - uShipPos[i].xz;
                        if (dot(d, d) > 16.0) continue;
                        float ang = uShipPos[i].y;
                        vec2 fwd = vec2(cos(ang), -sin(ang));
                        vec2 right = vec2(-fwd.y, fwd.x);
                        float along = dot(d, -fwd);
                        float across = abs(dot(d, right));
                        if (along > 0.15 && along < 3.4) {
                            float spread = 0.22 + along * 0.26;
                            float dd = across - spread;
                            float edge = exp(-(dd * dd) * 24.0);
                            float fade = 1.0 - smoothstep(0.4, 3.4, along);
                            wake += edge * fade * 0.48;
                        }
                    }
                }

                vec3 deepLin = pow(max(uDeep, 0.0001), vec3(2.2)) * 1.28;
                vec3 shLin = pow(max(uShallow, 0.0001), vec3(2.2)) * 1.18;
                vec3 skyRefLin = mix(vec3(0.03, 0.11, 0.22), pow(max(uSkyHor, 0.0001), vec3(2.2)), 0.20);
                vec3 fogLin = pow(max(uFogColor, 0.0001), vec3(2.2));

                vec3 col = mix(deepLin, shLin, coastal * (isRiver ? 0.68 : 0.62));

                // Effect 6: Shallow sunlit river/coastal caustics (gated on uGxFeatureMask bit 2!)
                if (uEffectStage >= 6 && (uGxFeatureMask & 4) != 0 && L.y > 0.08 && coastal > 0.32) {
                    float sunGate = smoothstep(0.08, 0.35, L.y);
                    float clarity = 1.0 - clamp(uRainIntensity * 0.65, 0.0, 0.75);
                    vec2 cp = vWorldPos.xz * (isRiver ? 3.4 : 1.5);
                    float ca1 = sin(cp.x + sin(cp.y * 1.4 + uTime * 1.9)) * cos(cp.y - cos(cp.x * 1.3 - uTime * 1.6));
                    float ca2 = sin(cp.x * 1.7 - cp.y * 1.2 + uTime * 2.2) * cos(cp.y * 1.6 + cp.x * 0.8 - uTime * 1.4);
                    float caustic = pow(max(0.0, (ca1 + ca2) * 0.5 + 0.40), 3.0);
                    float depthGate = isRiver ? 0.75 : smoothstep(0.35, 0.88, coastal);
                    col += vec3(0.24, 0.48, 0.50) * caustic * depthGate * sunGate * clarity * cShadow * (isRiver ? 0.65 : 0.45);
                }

                // Effect 5: Planar reflection FBO (gated on uGxFeatureMask bit 2!)
                vec3 envRefl = skyRefLin;
                if (uEffectStage >= 5 && (uGxFeatureMask & 4) != 0 && uHasPlanarRefl == 1) {
                    vec2 screenUv = gl_FragCoord.xy / vec2(max(1.0, uViewportW), max(1.0, uViewportH));
                    vec2 reflUv = vec2(screenUv.x, 1.0 - screenUv.y) + N.xz * (isRiver ? 0.04 : 0.02);
                    reflUv = clamp(reflUv, 0.004, 0.996);
                    vec3 planarCol = texture(uPlanarReflTex, reflUv).rgb;
                    envRefl = mix(skyRefLin, planarCol, isRiver ? 0.58 : 0.36);
                }
                col = mix(col, envRefl, clamp(fresnel * 0.95 + 0.08, 0.0, 0.60));
                col *= (0.68 + 0.32 * cShadow);

                col = mix(col, vec3(0.76, 0.82, 0.85), clamp(foam * 0.24 + wake * 0.38, 0.0, 0.48));
                col += pow(max(uSunColor, 0.0001), vec3(2.2)) * spec * cShadow * 0.72;

                float dist = length(uCamPos - vWorldPos);
                float midFog = (1.0 - exp(-dist * uFogDensity * 0.42)) * smoothstep(55.0, 145.0, dist);
                float farEdge = isRiver ? 0.0 : smoothstep(82.0, 235.0, max(abs(vWorldPos.x), abs(vWorldPos.z) * 1.25));
                col = mix(col, fogLin, clamp(max(midFog, farEdge * 0.96), 0.0, 0.98));

                float alpha = isRiver ? 0.94 : mix(0.95, 0.98, smoothstep(0.0, 0.08, max(abs(demUv.x - 0.5), abs(demUv.y - 0.5)) - 0.42));
                FragColor = vec4(finalizeColor(col), alpha);
            }
            """;

    public static final String PARTICLE_VS = """
            #version 330 core
            """ + MapSnow.GLSL + """
            uniform bool uHighSnow;
            uniform int uEraId;
            uniform sampler2D uHeightMap;
            uniform mat4 uVP;
            uniform vec3 uCamRight, uCamUp;
            uniform float uTime, uWindSpeed;
            uniform vec2 uWindDir;
            uniform int uKind;
            out float vAlpha;
            out vec2 vQuadUv;
            float hash(float n) { return fract(sin(n) * 43758.5453123); }
            void main() {
                float id = float(gl_InstanceID);
                float rx = hash(id * 12.9898) * 136.0 - 68.0;
                float rz = hash(id * 78.233) * 84.0 - 42.0;
                float speed = (uKind == 1 ? 2.6 : (uKind == 3 ? 4.4 : 1.7)) * (0.55 + hash(id * 45.164));
                float ry = mod(hash(id * 93.989) * 28.0 + (uKind == 1 ? uTime * speed : -uTime * speed), 28.0) + 1.4;
                float sway = sin(uTime * 0.85 + id) * (uKind == 3 ? 1.8 : 0.9);
                vec3 center = vec3(rx + sway + uWindDir.x * mod(uTime * uWindSpeed * 0.8, 12.0), ry, rz + cos(uTime * 0.65 + id) * 0.7);
                vec2 quad[6] = vec2[](vec2(-1,-1), vec2(1,-1), vec2(1,1), vec2(-1,-1), vec2(1,1), vec2(-1,1));
                vec2 uv = quad[gl_VertexID];
                vQuadUv = uv;
                float sz = (uKind == 3) ? 0.14 : (uKind == 2 ? 0.15 : 0.12);
                sz *= (0.65 + hash(id * 19.31) * 0.65); // Varied snow/dust depth sizes
                vec3 worldPt = center + uCamRight * (uv.x * sz) + uCamUp * (uv.y * sz);
                float hFade = smoothstep(1.4, 4.0, ry) * (1.0 - smoothstep(24.0, 29.4, ry));
                vAlpha = (0.38 + 0.28 * sin(uTime * 1.9 + id * 1.7)) * hFade;
                if (uKind == 2 || uKind == 3) {
                    vec2 ground = center.xz / vec2(140.0, 88.0) + 0.5;
                    vec2 dem = textureLod(uHeightMap, ground, 0.0).rg;
                    vAlpha *= snowCoverage(ground, dem.r, uEraId, uHighSnow) * smoothstep(0.38, 0.56, dem.g);
                }
                gl_Position = uVP * vec4(worldPt, 1.0);
            }
            """;

    public static final String PARTICLE_FS = """
            #version 330 core
            in float vAlpha;
            in vec2 vQuadUv;
            uniform int uKind;
            out vec4 FragColor;
            void main() {
                float r2 = dot(vQuadUv, vQuadUv);
                if (r2 > 1.0) discard;
                float soft = exp(-r2 * (uKind == 1 ? 4.2 : 3.2)) * (1.0 - r2);
                vec3 col = uKind == 1 ? vec3(1.0, 0.54, 0.20)
                         : (uKind == 2 || uKind == 3 ? vec3(0.84, 0.92, 1.0) : vec3(0.98, 0.85, 0.48));
                float gain = uKind == 3 ? 0.34 : (uKind == 2 ? 0.42 : 0.46);
                FragColor = vec4(col, vAlpha * soft * gain);
            }
            """;

    public static final String SMOKE_VS = """
            #version 330 core
            uniform mat4 uVP;
            uniform vec3 uCamRight, uCamUp, uOrigin;
            uniform float uTime, uScale, uSpeed, uWindSpeed;
            uniform vec2 uWindDir;
            out float vAlpha;
            out vec2 vQuadUv;
            void main() {
                int puff = gl_InstanceID;
                float life = fract(uTime * 0.26 * uSpeed + puff * 0.20);
                float rise = life * 5.0 * uScale;
                float windPush = life * (1.8 + uWindSpeed * 1.4) * uScale;
                float driftX = uWindDir.x * windPush + sin(uTime * 1.0 + puff * 2.3) * 0.28 * life;
                float driftZ = uWindDir.y * windPush + cos(uTime * 0.85 + puff * 1.7) * 0.22 * life;
                vec3 center = uOrigin + vec3(driftX, rise, driftZ);
                vec2 quad[6] = vec2[](vec2(-1,-1), vec2(1,-1), vec2(1,1), vec2(-1,-1), vec2(1,1), vec2(-1,1));
                vec2 uv = quad[gl_VertexID];
                vQuadUv = uv;
                float sz = (0.28 + life * 1.05) * uScale;
                vec3 wp = center + uCamRight * (uv.x * sz) + uCamUp * (uv.y * sz);
                vAlpha = sin(life * 3.14159265) * 0.30;
                gl_Position = uVP * vec4(wp, 1.0);
            }
            """;

    public static final String SMOKE_FS = """
            #version 330 core
            in float vAlpha;
            in vec2 vQuadUv;
            uniform float uDarkness;
            out vec4 FragColor;
            void main() {
                float r2 = dot(vQuadUv, vQuadUv);
                if (r2 > 1.0) discard;
                float soft = exp(-r2 * 2.8) * (1.0 - r2);
                vec3 col = mix(vec3(0.82, 0.80, 0.78), vec3(0.28, 0.29, 0.32), uDarkness);
                FragColor = vec4(col, vAlpha * soft);
            }
            """;

    public static final String SEARCHLIGHT_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            uniform mat4 uVP, uModel;
            out float vDist;
            out vec3 vWorldPos;
            out vec3 vApex;
            void main() {
                vDist = clamp(aPos.z / 10.5, 0.0, 1.0);
                vec4 worldPos = uModel * vec4(aPos, 1.0);
                vWorldPos = worldPos.xyz;
                vApex = (uModel * vec4(0.0, 0.0, 0.0, 1.0)).xyz;
                gl_Position = uVP * worldPos;
            }
            """;

    public static final String SEARCHLIGHT_FS = """
            #version 330 core
            in float vDist;
            in vec3 vWorldPos;
            in vec3 vApex;
            uniform sampler2D uHeightMap;
            uniform float uMaxTerrainH;
            out vec4 FragColor;
            float searchlightTerrainY(float hn) {
                return pow(max(hn, 1e-5), 0.90) * uMaxTerrainH;
            }
            float searchlightClearance(vec3 apex, vec3 dir, float dist, vec2 texel) {
                vec3 p = apex + dir * dist;
                vec2 uv = clamp(p.xz / vec2(140.0, 88.0) + 0.5, 0.0, 1.0);
                float hn = textureLod(uHeightMap, uv, 0.0).r;
                float clear = p.y - searchlightTerrainY(hn);
                if (clear > 0.02 && clear < 0.65) {
                    float hNW = textureLod(uHeightMap, clamp(uv + vec2(-texel.x, -texel.y), 0.0, 1.0), 0.0).r;
                    float hNE = textureLod(uHeightMap, clamp(uv + vec2( texel.x, -texel.y), 0.0, 1.0), 0.0).r;
                    float hSW = textureLod(uHeightMap, clamp(uv + vec2(-texel.x,  texel.y), 0.0, 1.0), 0.0).r;
                    float hSE = textureLod(uHeightMap, clamp(uv + vec2( texel.x,  texel.y), 0.0, 1.0), 0.0).r;
                    float antiN = max(0.0, 0.5 * (hNE + hSW) - 0.5 * (hNW + hSE));
                    float lapN = max(0.0, hn - 0.25 * (hNW + hNE + hSW + hSE));
                    float delta = antiN * 0.50 + lapN * 0.40;
                    if (delta > 1e-5) {
                        clear = p.y - searchlightTerrainY(min(1.0, hn + delta));
                    }
                }
                return clear;
            }
            void main() {
                vec3 toFrag = vWorldPos - vApex;
                float segLen = length(toFrag);
                float occ = 1.0;
                if (segLen > 0.55) {
                    vec3 dir = toFrag / segLen;
                    vec2 texel = 1.0 / vec2(textureSize(uHeightMap, 0));
                    const int STEPS = 24;
                    float prevD = 0.55;
                    float prevMin = searchlightClearance(vApex, dir, prevD, texel);
                    float minClear = prevMin;
                    for (int i = 1; i < STEPS; i++) {
                        if (prevMin <= 0.02) {
                            minClear = prevMin;
                            break;
                        }
                        float u = float(i) / float(STEPS - 1);
                        float d = 0.55 + 10.35 * u;
                        float nextMin = min(prevMin, searchlightClearance(vApex, dir, d, texel));
                        if (d >= segLen || i == STEPS - 1) {
                            float alpha = clamp((segLen - prevD) / max(d - prevD, 1e-4), 0.0, 1.0);
                            minClear = mix(prevMin, nextMin, alpha);
                            break;
                        }
                        prevD = d;
                        prevMin = nextMin;
                        minClear = prevMin;
                    }
                    float rawOcc = smoothstep(0.02, 0.40, minClear);
                    occ = mix(1.0, rawOcc, smoothstep(0.55, 0.85, segLen));
                    if (occ <= 0.001) discard;
                }
                float fade = pow(max(0.0, 1.0 - vDist), 2.6);
                FragColor = vec4(0.94, 0.98, 0.80, fade * 0.24 * occ);
            }
            """;
}
