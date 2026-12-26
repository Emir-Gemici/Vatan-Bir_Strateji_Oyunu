package com.vatan.graphics;

/**
 * GLSL 3.30 Core shaders for VATAN's real living 3D historical world:
 * - Hybrid procedural DEM-elevation + slope + biome PBR terrain (no white text-stretch artifacts!)
 * - Pure DEM heightmap-driven Fresnel ocean with surf foam, reflections & ship wake ripples
 * - Vertex-shader waving cloth war banners
 * - Soft camera-aligned billboard smoke plumes & atmospheric particles
 * - Translucent sweeping watchtower searchlight cones (Ch5 Hakkari)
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
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            layout(location=4) in vec4 aInst;
            uniform mat4 uVP, uLightSpace;
            uniform float uTime;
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
                float sway = sin(uTime * 1.15 + aInst.x * 0.37 + h * 6.28) * max(0.0, aPos.y - 0.25) * 0.036;
                rp.x += sway;
                vec3 wp = rp * aInst.w + aInst.xyz;
                vWorldPos = wp;
                vNrm = normalize(rn);
                vUv = aUv;
                float tint = 0.87 + h * 0.24;
                vCol = clamp(aCol * vec3(tint * 0.96, tint, tint * 0.92), 0.0, 1.0);
                vInstAo = mix(0.70, 1.0, clamp(aPos.y / 1.15, 0.0, 1.0));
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
            uniform float uTime, uPhase;
            uniform vec3 uBannerColor;
            out vec3 vWorldPos, vNrm, vCol;
            out vec2 vUv;
            out vec4 vLightPos;
            out float vInstAo;
            void main() {
                vec3 lp = aPos;
                float wave = sin(uTime * 4.4 + lp.x * 4.2 + uPhase) * lp.x * 0.16;
                float flutter = cos(uTime * 7.8 + lp.x * 7.5 + lp.y * 3.0 + uPhase) * lp.x * 0.04;
                lp.z += wave + flutter;
                lp.y += sin(uTime * 3.6 + lp.x * 3.4 + uPhase) * lp.x * 0.04;
                vec4 wp = uModel * vec4(lp, 1.0);
                vWorldPos = wp.xyz;
                vNrm = normalize(mat3(uModel) * vec3(0.0, 0.0, 1.0));
                vUv = aUv;
                vCol = uBannerColor * (0.90 + 0.16 * aUv.y);
                vInstAo = 1.0;
                vLightPos = uLightSpace * wp;
                gl_Position = uVP * wp;
            }
            """;

    public static final String PBR_FS = """
            #version 330 core
            in vec3 vWorldPos, vNrm, vCol;
            in vec2 vUv;
            in vec4 vLightPos;
            in float vInstAo;
            out vec4 FragColor;

            uniform sampler2D uAlbedoTex, uNormalMap, uRoughMap, uHeightMap;
            uniform sampler2DShadow uShadowMap;
            uniform int uMaterialMode; // 0=architecture/props, 1=DEM terrain, 2=distant skirt, 3=road, 4=emissive glow
            uniform int uUseTex, uUseNormalMap, uShadowEnabled, uBloom, uPointLightCount, uEraId, uNeutralClay;
            uniform vec3 uCamPos, uSunDir, uSunColor, uAmbientSky, uAmbientGround, uFogColor;
            uniform float uRoughness, uMetallic, uFogDensity, uFogHeightFalloff, uExposure;
            uniform vec3 uPointLightPos[8];
            uniform vec3 uPointLightCol[8];

            float ign(vec2 p) {
                return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
            }
            float hash21(vec2 p) {
                return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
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
                for (int i = 0; i < 4; i++) {
                    s += a * vnoise(p);
                    p = p * 2.07 + vec2(3.1, 5.7);
                    a *= 0.5;
                }
                return s;
            }
            float computeShadow(vec4 lp, vec3 N, vec3 L) {
                if (uShadowEnabled == 0 || uMaterialMode == 2) return 1.0;
                vec3 proj = lp.xyz / lp.w * 0.5 + 0.5;
                if (proj.z > 1.0 || proj.x < 0.0 || proj.x > 1.0 || proj.y < 0.0 || proj.y > 1.0) return 1.0;
                vec2 texel = 1.0 / vec2(textureSize(uShadowMap, 0));
                float bias = max(0.0022 * (1.0 - max(dot(N, L), 0.0)), max(texel.x * 1.35, 0.00055));
                float angle = ign(gl_FragCoord.xy) * 6.2831853;
                float ca = cos(angle), sa = sin(angle);
                mat2 rot = mat2(ca, -sa, sa, ca);
                const vec2 poisson[12] = vec2[](
                    vec2(-0.326, -0.406), vec2(-0.840, -0.074), vec2(-0.696,  0.457),
                    vec2(-0.203,  0.621), vec2( 0.962, -0.195), vec2( 0.473, -0.480),
                    vec2( 0.519,  0.767), vec2( 0.185, -0.893), vec2( 0.507,  0.064),
                    vec2( 0.896,  0.412), vec2(-0.322, -0.933), vec2(-0.792, -0.598)
                );
                float sum = 0.0;
                for (int i = 0; i < 12; i++) {
                    vec2 ofs = (rot * poisson[i]) * texel * 1.55;
                    sum += texture(uShadowMap, vec3(proj.xy + ofs, proj.z - bias));
                }
                return sum / 12.0;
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

            vec3 computeProceduralBiome(vec3 wp, vec3 N, float hNorm, float landMask) {
                float slope = 1.0 - max(0.0, N.y);
                float nCoarse = fbm(wp.xz * 0.16);
                float nFine = fbm(wp.xz * 0.85);
                float nStrata = sin(wp.y * 4.8 + nCoarse * 3.2) * 0.5 + 0.5;
                float eastMask = smoothstep(-2.0, 26.0, wp.x);

                vec3 sand = vec3(0.64, 0.54, 0.37);
                vec3 lowland = (uEraId == 5) ? vec3(0.18, 0.24, 0.19)
                             : (uEraId == 4 ? vec3(0.19, 0.30, 0.19) : vec3(0.19, 0.33, 0.14));
                vec3 steppe = (uEraId == 5) ? vec3(0.26, 0.29, 0.27)
                            : (uEraId == 4 ? vec3(0.36, 0.36, 0.31) : vec3(0.49, 0.40, 0.24));
                vec3 rockCol = (uEraId == 4) ? mix(vec3(0.21, 0.23, 0.27), vec3(0.34, 0.36, 0.41), nStrata)
                             : (uEraId == 5 ? mix(vec3(0.21, 0.26, 0.31), vec3(0.38, 0.43, 0.48), nStrata)
                                            : mix(vec3(0.32, 0.28, 0.22), vec3(0.50, 0.43, 0.34), nStrata));
                vec3 snowCol = (uEraId == 5) ? vec3(0.62, 0.72, 0.84) : vec3(0.84, 0.89, 0.94);

                // Coastal sandy beach -> Mediterranean olive/emerald -> dry steppe plateau
                vec3 col = mix(sand, lowland, smoothstep(0.03, 0.12, hNorm));
                float plateauMix = smoothstep(0.18, 0.44, hNorm + (nCoarse - 0.5) * 0.16);
                // Keep Trabzon/Black Sea coast lush green even in Ch4!
                float blackSeaWet = (uEraId != 5) ? smoothstep(-6.0, -24.0, wp.z) * (1.0 - smoothstep(0.12, 0.28, hNorm)) : 0.0;
                col = mix(col, steppe, plateauMix * (1.0 - blackSeaWet * 0.8));

                // Subtle organic grass/soil grain breaking uniform smoothness
                col *= (0.86 + nFine * 0.28);

                // Stratified rocky cliff ledges on steep slopes
                float rockMask = smoothstep(0.16, 0.38, slope + (nFine - 0.5) * 0.08);
                col = mix(col, rockCol, rockMask * 0.92);

                // Elevation-gated snowline (UI-23 fix: Trabzon stays green in Ch4!)
                float snowGate = 0.0;
                if (uEraId == 4) {
                    snowGate = smoothstep(0.25, 0.44, hNorm + eastMask * 0.14 - slope * 0.24 + (nCoarse - 0.5) * 0.10);
                } else if (uEraId == 5) {
                    snowGate = smoothstep(0.46, 0.70, hNorm - slope * 0.22 + (nCoarse - 0.5) * 0.12);
                } else {
                    snowGate = smoothstep(0.68, 0.86, hNorm - slope * 0.22 + (nCoarse - 0.5) * 0.08);
                }
                col = mix(col, snowCol, snowGate * (1.0 - smoothstep(0.48, 0.70, slope)));

                // Gentle submerged seabed tint under water
                if (landMask < 0.5 && uEraId != 5) {
                    col = mix(vec3(0.08, 0.14, 0.18), sand * 0.65, smoothstep(0.0, 0.05, hNorm));
                }
                return col;
            }

            void main() {
                vec3 N = normalize(vNrm);
                float dist = length(uCamPos - vWorldPos);
                vec3 base;
                float rough = uRoughness;
                float metallic = uMetallic;

                if (uMaterialMode == 4) {
                    // Emissive beacons & campaign arc dots
                    vec3 em = pow(max(vCol, 0.001), vec3(2.2)) * 2.1;
                    em = aces(em * uExposure);
                    FragColor = vec4(pow(em, vec3(1.0 / 2.2)), 1.0);
                    return;
                }

                if (uMaterialMode == 1) {
                    vec2 hm = texture(uHeightMap, vUv).rg;
                    float hNorm = hm.r;
                    float landMask = hm.g;
                    if (uUseNormalMap == 1) {
                        vec3 mn = texture(uNormalMap, vUv).rgb * 2.0 - 1.0;
                        vec3 mapped = normalize(vec3(mn.x, max(0.22, mn.z), mn.y));
                        float nrmWeight = mix(0.55, 0.20, smoothstep(55.0, 150.0, dist));
                        N = normalize(mix(N, mapped, nrmWeight));
                    }
                    // Primary crisp procedural DEM biome PBR (~78-82%)
                    vec3 proc = computeProceduralBiome(vWorldPos, N, hNorm, landMask);
                    base = proc;
                    // Gentle macro border/river tint from geo/*.png (~20%), masked off steep slopes & anomalous white text!
                    if (uUseTex == 1 && landMask > 0.5) {
                        vec3 texRgb = texture(uAlbedoTex, vUv).rgb;
                        float lum = dot(texRgb, vec3(0.299, 0.587, 0.114));
                        float slope = 1.0 - max(0.0, N.y);
                        float notWhiteLabel = 1.0 - smoothstep(0.68, 0.88, lum) * (1.0 - smoothstep(0.58, 0.78, hNorm));
                        float notSteepCliff = 1.0 - smoothstep(0.20, 0.42, slope);
                        float texWeight = (uEraId == 5 ? 0.10 : 0.20) * notWhiteLabel * notSteepCliff;
                        base = mix(proc, texRgb, clamp(texWeight, 0.0, 0.28));
                    }
                    rough = uUseNormalMap == 1 ? mix(0.84, texture(uRoughMap, vUv).r, 0.55) : 0.84;
                    metallic = 0.02;
                } else if (uMaterialMode == 3) {
                    // Cobble / dirt road grain
                    float n = fbm(vWorldPos.xz * 2.2);
                    base = vCol * (0.86 + n * 0.28);
                    rough = 0.90;
                    metallic = 0.0;
                } else if (uMaterialMode == 2) {
                    // Distant horizon mountain ring with soft fbm rock shading
                    float n = fbm(vWorldPos.xz * 0.05);
                    base = vCol * (0.82 + n * 0.34);
                    rough = 0.92;
                    metallic = 0.0;
                } else {
                    // Multi-part architecture, ships, camps, trees (micro masonry/grain variation)
                    float grain = vnoise(vWorldPos.xz * 3.8 + vWorldPos.y * 2.6) - 0.5;
                    base = clamp(vCol * (1.0 + grain * 0.09), 0.0, 1.0);
                }

                if (uNeutralClay == 1) {
                    base = vec3(0.58, 0.56, 0.53);
                    rough = 0.78;
                    metallic = 0.0;
                }

                base = pow(max(base, 0.0001), vec3(2.2)) * vInstAo;
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 L = normalize(uSunDir);
                vec3 H = normalize(V + L);

                float NdL = max(dot(N, L), 0.0);
                float NdV = max(dot(N, V), 0.001);
                float NdH = max(dot(N, H), 0.0);
                vec3 F0 = mix(vec3(0.04), base, metallic);
                vec3 F = F0 + (1.0 - F0) * pow(1.0 - max(dot(H, V), 0.0), 5.0);
                float D = ggx(NdH, max(0.08, rough));
                vec3 spec = (D * F) / max(4.0 * NdV * NdL, 0.05);
                vec3 diff = (1.0 - F) * (1.0 - metallic) * base / 3.14159265;
                float shadow = computeShadow(vLightPos, N, L);

                // Warm directional key + crisp sky/ground hemisphere fill
                vec3 col = (diff + spec * 0.48) * uSunColor * NdL * (0.26 + 0.74 * shadow);
                float hemi = N.y * 0.5 + 0.5;
                col += base * mix(uAmbientGround, uAmbientSky, hemi) * 0.92;

                // Subtle rim backlight separating domes, towers & ridges from distant haze
                float rim = pow(1.0 - NdV, 3.4) * smoothstep(-0.1, 0.7, N.y);
                col += uSunColor * rim * (uEraId == 5 ? 0.16 : 0.09);

                // Dynamic crisis, campfire hearth & Hakkari tactical beacon point lights
                for (int i = 0; i < 8; i++) {
                    if (i >= uPointLightCount) break;
                    vec3 toL = uPointLightPos[i] - vWorldPos;
                    float dist2 = dot(toL, toL) + 4.0;
                    vec3 pl = normalize(toL);
                    float atten = 1.0 / (1.0 + 0.025 * dist2);
                    float pNdL = max(dot(N, pl), 0.18);
                    col += base * uPointLightCol[i] * pNdL * atten;
                }

                // Seamless aerial perspective fog into Rayleigh/Mie horizon color (NO black slab edge!)
                vec3 fogLin = pow(max(uFogColor, 0.0001), vec3(2.2));
                float hFactor = exp(-max(0.0, vWorldPos.y) * uFogHeightFalloff);
                float distFog = 1.0 - exp(-dist * uFogDensity * (0.42 + 0.58 * hFactor));
                float skirtFade = (uMaterialMode == 2)
                        ? smoothstep(75.0, 235.0, max(abs(vWorldPos.x), abs(vWorldPos.z) * 1.25))
                        : 0.0;
                float fogAmt = clamp(max(distFog, skirtFade * 0.95), 0.0, 0.96);
                col = mix(col, fogLin, fogAmt);

                if (uBloom == 1) {
                    float lum = dot(col, vec3(0.2126, 0.7152, 0.0722));
                    if (lum > 0.76) col += (col - 0.76) * 0.28;
                }
                col = aces(col * uExposure);
                col = pow(col, vec3(1.0 / 2.2));
                FragColor = vec4(col, 1.0);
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

            uniform sampler2D uHeightMap; // R=normalized DEM height, G=landmask (ZERO geo/*.png text!)
            uniform vec3 uCamPos, uSunDir, uSunColor, uDeep, uShallow, uFogColor, uSkyHor;
            uniform float uFogDensity, uTime, uExposure;
            uniform int uShipCount;
            uniform vec3 uShipPos[8]; // xz = world pos, y = heading radians

            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            void main() {
                // Convert world pos directly into playable DEM UV [0..1]
                vec2 demUv = vec2(vWorldPos.x / 140.0 + 0.5, vWorldPos.z / 88.0 + 0.5);
                bool insideDem = demUv.x >= 0.0 && demUv.x <= 1.0 && demUv.y >= 0.0 && demUv.y <= 1.0;

                float coastal = 0.0;
                float foam = 0.0;
                if (insideDem) {
                    vec2 hm = texture(uHeightMap, demUv).rg;
                    // Sample tiny neighborhood in DEM height texture for crisp coastal surf & turquoise shelf!
                    vec2 tx = vec2(1.0 / 260.0, 1.0 / 190.0);
                    float nb = max(max(texture(uHeightMap, demUv + vec2(tx.x, 0.0)).g,
                                       texture(uHeightMap, demUv - vec2(tx.x, 0.0)).g),
                                   max(texture(uHeightMap, demUv + vec2(0.0, tx.y)).g,
                                       texture(uHeightMap, demUv - vec2(0.0, tx.y)).g));
                    float nb2 = max(max(texture(uHeightMap, demUv + vec2(tx.x * 2.5, 0.0)).g,
                                        texture(uHeightMap, demUv - vec2(tx.x * 2.5, 0.0)).g),
                                    max(texture(uHeightMap, demUv + vec2(0.0, tx.y * 2.5)).g,
                                        texture(uHeightMap, demUv - vec2(0.0, tx.y * 2.5)).g));
                    coastal = clamp(nb * 0.65 + nb2 * 0.40, 0.0, 1.0);
                    float waveBeat = 0.5 + 0.5 * sin(uTime * 2.4 + vWorldPos.x * 1.9 + vWorldPos.z * 1.5);
                    foam = smoothstep(0.35, 0.90, nb) * (1.0 - hm.g * 0.25) * (0.45 + 0.55 * waveBeat);
                }

                // Multi-octave glistening wave normals
                float w1 = sin(vWorldPos.x * 0.34 + uTime * 1.05) * cos(vWorldPos.z * 0.31 + uTime * 0.78);
                float w2 = sin(vWorldPos.x * 0.85 - vWorldPos.z * 0.64 - uTime * 1.42);
                float w3 = cos(vWorldPos.x * 1.80 + vWorldPos.z * 1.40 + uTime * 2.05) * 0.38;
                vec3 N = normalize(vec3((w1 + w2 + w3) * 0.042, 1.0, (w1 - w2 + w3) * 0.042));

                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 L = normalize(uSunDir);
                vec3 H = normalize(V + L);
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.8);
                float spec = pow(max(dot(N, H), 0.0), 120.0);

                // Ship wake V-foam ripples behind active vessels!
                float wake = 0.0;
                for (int i = 0; i < 8; i++) {
                    if (i >= uShipCount) break;
                    vec2 d = vWorldPos.xz - uShipPos[i].xz;
                    float ang = uShipPos[i].y;
                    vec2 fwd = vec2(cos(ang), -sin(ang));
                    vec2 right = vec2(-fwd.y, fwd.x);
                    float along = dot(d, -fwd);
                    float across = abs(dot(d, right));
                    if (along > 0.2 && along < 5.5) {
                        float spread = 0.35 + along * 0.36;
                        float edge = exp(-pow(across - spread, 2.0) * 14.0);
                        float fade = 1.0 - smoothstep(0.5, 5.5, along);
                        wake += edge * fade * 0.62;
                    }
                }

                vec3 deepLin = pow(max(uDeep, 0.0001), vec3(2.2));
                vec3 shLin = pow(max(uShallow, 0.0001), vec3(2.2));
                vec3 coolSkyRef = mix(vec3(0.03, 0.11, 0.20), pow(max(uSkyHor, 0.0001), vec3(2.2)), 0.35);
                vec3 fogLin = pow(max(uFogColor, 0.0001), vec3(2.2));

                vec3 col = mix(deepLin, shLin, coastal * 0.68 + fresnel * 0.22);
                col = mix(col, coolSkyRef, fresnel * 0.32);
                col = mix(col, vec3(0.84, 0.90, 0.93), clamp(foam * 0.36 + wake * 0.65, 0.0, 0.78));
                col += pow(max(uSunColor, 0.0001), vec3(2.2)) * spec * 1.18;

                // Seamless fade of extended ocean skirt straight into atmospheric horizon haze (kills edge seam!)
                float dist = length(uCamPos - vWorldPos);
                float midFog = (1.0 - exp(-dist * uFogDensity * 0.45)) * smoothstep(55.0, 145.0, dist);
                float farEdge = smoothstep(82.0, 235.0, max(abs(vWorldPos.x), abs(vWorldPos.z) * 1.25));
                col = mix(col, fogLin, clamp(max(midFog, farEdge * 0.96), 0.0, 0.98));

                col = pow(aces(col * uExposure), vec3(1.0 / 2.2));
                float alpha = mix(0.95, 0.98, smoothstep(0.0, 0.08, max(abs(demUv.x - 0.5), abs(demUv.y - 0.5)) - 0.42));
                FragColor = vec4(col, alpha);
            }
            """;

    public static final String PARTICLE_VS = """
            #version 330 core
            uniform mat4 uVP;
            uniform vec3 uCamRight, uCamUp;
            uniform float uTime;
            uniform int uKind;
            out float vAlpha;
            out vec2 vQuadUv;
            float hash(float n) { return fract(sin(n) * 43758.5453123); }
            void main() {
                float id = float(gl_InstanceID);
                float rx = hash(id * 12.9898) * 136.0 - 68.0;
                float rz = hash(id * 78.233) * 84.0 - 42.0;
                float speed = (uKind == 1 ? 2.6 : (uKind == 3 ? 4.8 : 1.7)) * (0.6 + hash(id * 45.164));
                float ry = mod(hash(id * 93.989) * 28.0 + (uKind == 1 ? uTime * speed : -uTime * speed), 28.0) + 1.4;
                float sway = sin(uTime * 0.85 + id) * (uKind == 3 ? 2.0 : 0.9);
                vec3 center = vec3(rx + sway, ry, rz + cos(uTime * 0.65 + id) * 0.7);
                vec2 quad[6] = vec2[](vec2(-1,-1), vec2(1,-1), vec2(1,1), vec2(-1,-1), vec2(1,1), vec2(-1,1));
                vec2 uv = quad[gl_VertexID];
                vQuadUv = uv;
                float sz = (uKind == 3) ? 0.145 : (uKind == 2 ? 0.16 : 0.125);
                sz *= (0.72 + hash(id * 19.31) * 0.56);
                vec3 worldPt = center + uCamRight * (uv.x * sz) + uCamUp * (uv.y * sz);
                float hFade = smoothstep(1.4, 4.0, ry) * (1.0 - smoothstep(24.0, 29.4, ry));
                vAlpha = (0.40 + 0.28 * sin(uTime * 1.9 + id * 1.7)) * hFade;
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
                float gain = uKind == 3 ? 0.36 : (uKind == 2 ? 0.44 : 0.48);
                FragColor = vec4(col, vAlpha * soft * gain);
            }
            """;

    public static final String SMOKE_VS = """
            #version 330 core
            uniform mat4 uVP;
            uniform vec3 uCamRight, uCamUp, uOrigin;
            uniform float uTime, uScale, uSpeed;
            out float vAlpha;
            out vec2 vQuadUv;
            void main() {
                int puff = gl_InstanceID;
                float life = fract(uTime * 0.26 * uSpeed + puff * 0.20);
                float rise = life * 5.2 * uScale;
                float driftX = life * 2.4 * uScale + sin(uTime * 1.2 + puff * 2.3) * 0.32 * life;
                float driftZ = life * 0.9 * uScale + cos(uTime * 0.9 + puff * 1.7) * 0.24 * life;
                vec3 center = uOrigin + vec3(driftX, rise, driftZ);
                vec2 quad[6] = vec2[](vec2(-1,-1), vec2(1,-1), vec2(1,1), vec2(-1,-1), vec2(1,1), vec2(-1,1));
                vec2 uv = quad[gl_VertexID];
                vQuadUv = uv;
                float sz = (0.28 + life * 1.05) * uScale;
                vec3 wp = center + uCamRight * (uv.x * sz) + uCamUp * (uv.y * sz);
                vAlpha = sin(life * 3.14159265) * 0.32;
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
            void main() {
                vDist = clamp(aPos.z / 10.5, 0.0, 1.0);
                gl_Position = uVP * uModel * vec4(aPos, 1.0);
            }
            """;

    public static final String SEARCHLIGHT_FS = """
            #version 330 core
            in float vDist;
            out vec4 FragColor;
            void main() {
                float fade = pow(1.0 - vDist, 2.6);
                float alpha = fade * 0.28;
                FragColor = vec4(0.94, 0.98, 0.80, alpha);
            }
            """;
}
