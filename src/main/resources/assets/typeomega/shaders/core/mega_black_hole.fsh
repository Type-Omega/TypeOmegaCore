#version 150

// Black hole volume (D-525). Ported from GTLAdditions' Heart of the Universe black hole
// (gtladditions_heart_black_hole.fsh, Dragonators, GPL-3.0, relicensed to Type Omega under LGPL-3.0 with the author's
// permission; its look follows "Radiant Event Horizon"). See THIRD_PARTY_LICENSES.md.
// Changes: traced in view space from the effect's model matrix, the background is the real scene (the screen lens,
// mega_lens, bends it) instead of a painted star field, and the disk size, colours and spin come from fx.json.
//
// Units: model space has the Schwarzschild radius RS = 1; Hole.y = blocks per model unit.
// Hole = (proxy radius in model units, blocks per model unit, disk spin speed, strength).
// Disk = (inner radius, outer radius in model units, 0: no disk; z, w unused).
uniform mat4 ModelViewMat;
uniform float Time;
uniform vec4 Hole;
uniform vec4 Disk;
uniform vec4 ColorA;
uniform vec4 ColorB;

in vec3 viewPos;

out vec4 fragColor;

const float RS = 1.0;
const float ISCO = 3.0;
const int TRACE_STEPS = 200;

float hash(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float gNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0)), u.x),
        u.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    mat2 rot = mat2(0.866, 0.5, -0.5, 0.866);
    for (int i = 0; i < 4; i++) {
        v += a * gNoise(p);
        p = rot * p * 2.03 + vec2(47.0, 13.0);
        a *= 0.49;
    }
    return v;
}

vec3 blackbody(float t) {
    t = clamp(t, 0.0, 2.5);
    vec3 c = mix(vec3(1.0, 0.18, 0.0), vec3(1.0, 0.55, 0.12), smoothstep(0.0, 0.3, t));
    c = mix(c, vec3(1.0, 0.93, 0.82), smoothstep(0.3, 0.8, t));
    return mix(c, vec3(0.65, 0.82, 1.0), smoothstep(0.8, 1.8, t));
}

vec4 shadeDisk(vec3 hit, vec3 vel, float time, int crossing) {
    float diskIn = Disk.x;
    float diskOut = Disk.y;
    float r = length(hit.xz);
    if (r < diskIn * 0.55 || r > diskOut * 1.04) return vec4(0.0);

    float xr = ISCO / max(r, 0.01);
    float temp = pow(ISCO / r, 0.75) * pow(max(0.001, 1.0 - sqrt(xr)), 0.25);
    temp *= sqrt(max(0.02, 1.0 - RS / r));

    float logR = log2(max(r, 0.1));
    float omega = max(sqrt(0.5 * RS / (r * r * r)), 0.04) * 10.0;
    float rotAngle = time * omega;
    float ca = cos(rotAngle);
    float sa = sin(rotAngle);
    vec2 rotXZ = vec2(hit.x * ca - hit.z * sa, hit.x * sa + hit.z * ca);

    float cloud = fbm(rotXZ * 1.15 + vec2(logR * 3.0));
    float detail = gNoise(rotXZ * 3.6 + vec2(100.0 + time * 0.15, time * 0.10));
    float ringA = sin(r * 10.0 + rotAngle * r * 0.30) * 0.5 + 0.5;
    float ringB = sin(r * 20.0 - rotAngle * r * 0.15) * 0.5 + 0.5;
    float rings = 0.42 + 0.58 * (ringA * 0.56 + ringB * 0.44);
    float tex = (0.22 + 0.78 * cloud) * (0.72 + 0.28 * detail) * rings;

    // EN: Doppler beaming: the side of the disk coming at the camera is brighter and bluer.
    // PT: Feixe Doppler: o lado do disco que vem na direção da câmera fica mais claro e mais azul.
    // ZH: 多普勒增亮：朝向镜头运动的一侧吸积盘更亮、更偏蓝。
    float orbSpeed = sqrt(0.5 * RS / max(r, diskIn));
    vec3 orbDir = normalize(vec3(-hit.z, 0.0, hit.x));
    float doppler = max(0.15, 1.0 + 2.0 * dot(normalize(vel), orbDir) * orbSpeed);
    float dopplerBoost = doppler * doppler * doppler;

    float intensity = temp * tex * 6.0;
    intensity *= smoothstep(diskIn * 0.70, diskIn * 1.18, r);
    intensity *= 0.34 + 0.66 * smoothstep(ISCO * 0.85, ISCO * 1.22, r);
    intensity *= 1.0 - smoothstep(diskOut * 0.56, diskOut, r);

    float colorTemp = temp * pow(doppler, 1.8) * 1.2;
    vec3 color = blackbody(colorTemp);
    color = mix(color, mix(ColorB.rgb, ColorA.rgb, clamp(colorTemp, 0.0, 1.0)), 0.25);
    color *= intensity * dopplerBoost * 1.35;

    float alpha = clamp(intensity * 1.3, 0.0, 0.96);
    if (crossing >= 2) {
        color *= 0.15;
        alpha *= 0.15;
    }
    return vec4(color, alpha);
}

vec3 toneMap(vec3 color) {
    color *= 1.05;
    vec3 a = color * (color + 0.0245786) - 0.000090537;
    vec3 b = color * (0.983729 * color + 0.4329510) + 0.238081;
    return pow(max(a / b, vec3(0.0)), vec3(0.92));
}

void main() {
    float proxy = Hole.x;
    float scale = max(Hole.y, 1e-4);
    vec3 right = ModelViewMat[0].xyz;
    vec3 up = ModelViewMat[1].xyz;
    vec3 forward = ModelViewMat[2].xyz;
    // The model matrix is scaled by the proxy radius in blocks; its columns give the axes and that scale.
    float blocks = length(up);
    right /= length(right);
    up /= blocks;
    forward /= length(forward);
    vec3 centre = ModelViewMat[3].xyz;

    vec3 ray = normalize(viewPos);
    vec3 off = -centre;
    float b = dot(off, ray);
    float c = dot(off, off) - blocks * blocks;
    float h = b * b - c;
    if (h < 0.0) discard;
    h = sqrt(h);
    float entryT = max(-b - h, 0.0);
    float exitT = -b + h;
    if (exitT <= 0.0) discard;
    // EN: One face per pixel, with culling off: from outside only the near face, from inside the far one.
    // PT: Uma face por pixel, sem culling: de fora só a face da frente, de dentro a do fundo.
    // ZH: 关闭剔除时每像素只取一面：在外部取近面，在内部取远面。
    if (-b - h > 0.0 && length(viewPos) > -b) discard;

    // EN: Fade near the proxy's edge, so the glow ends softly instead of at the sphere drawn round it.
    // PT: Esmaece perto da borda da esfera-proxy, para o brilho acabar suave e não no contorno dela.
    // ZH: 在代理球边缘附近淡出，使辉光柔和结束，而不是止于包围球的轮廓。
    float closestT = clamp(dot(centre, ray), entryT, exitT);
    float closest = length(ray * closestT - centre) / blocks;
    float edgeFade = 1.0 - smoothstep(0.72, 1.0, closest);
    if (edgeFade < 0.0005) discard;

    vec3 entry = ray * entryT - centre;
    vec3 pos = vec3(dot(entry, right), dot(entry, up), dot(entry, forward)) / scale;
    vec3 vel = normalize(vec3(dot(ray, right), dot(ray, up), dot(ray, forward)));

    vec3 l = cross(pos, vel);
    float gravCoeff = -1.5 * RS * dot(l, l);
    float minR = 1000.0;
    bool absorbed = false;
    int crossings = 0;
    vec4 diskAccum = vec4(0.0);
    vec3 glow = vec3(0.0);
    float diskTime = Time * Hole.z;
    bool hasDisk = Disk.y > 0.0;
    float far = proxy * 1.05;

    for (int i = 0; i < TRACE_STEPS; i++) {
        float r = length(pos);
        float step = 0.16 * clamp(r - 0.4 * RS, 0.06, 3.5);
        float invR2 = 1.0 / (r * r);
        vec3 acc = (gravCoeff * invR2 * invR2 / r) * pos;
        vec3 nextPos = pos + vel * step + 0.5 * acc * step * step;
        float nextR = length(nextPos);
        float invNextR2 = 1.0 / (nextR * nextR);
        vec3 nextAcc = (gravCoeff * invNextR2 * invNextR2 / nextR) * nextPos;
        vec3 nextVel = vel + 0.5 * (acc + nextAcc) * step;
        minR = min(minR, nextR);

        if (hasDisk && pos.y * nextPos.y < 0.0 && diskAccum.a < 0.97) {
            vec3 hit = mix(pos, nextPos, pos.y / (pos.y - nextPos.y));
            vec4 disk = shadeDisk(hit, vel, diskTime, crossings);
            diskAccum.rgb += disk.rgb * disk.a * (1.0 - diskAccum.a);
            diskAccum.a += disk.a * (1.0 - diskAccum.a);
            float bright = dot(disk.rgb, vec3(0.30, 0.50, 0.20)) * disk.a;
            glow += disk.rgb * 0.025 * max(bright - 0.22, 0.0);
            crossings++;
        }
        if (nextR < 6.0) {
            float photonDist = abs(nextR - 1.5 * RS);
            glow += ColorA.rgb * vec3(0.75, 0.48, 0.22) * 1.6 / (1.0 + photonDist * photonDist * 22.0) * step * 0.0009
                / max(nextR * nextR, 0.2);
            glow += ColorB.rgb * vec3(0.55, 0.24, 0.08) * 1.6 * exp(-(nextR - RS) * 3.5) * step * 0.002;
        }
        if (nextR < RS * 0.35) {
            absorbed = true;
            break;
        }
        if (nextR > far && nextR > r) break;
        pos = nextPos;
        vel = nextVel;
    }

    float shadow = absorbed ? edgeFade : 0.0;
    float ringDist = abs(minR - 1.5 * RS);
    float photonRing = exp(-ringDist * ringDist * 34.0) * edgeFade;
    vec3 ringColor = ColorA.rgb * photonRing * 0.22;

    float strength = Hole.w;
    float emissionAlpha = clamp(max(diskAccum.a, photonRing * 0.42), 0.0, 0.98) * edgeFade * strength;
    vec3 emission = toneMap((diskAccum.rgb + glow + ringColor) * edgeFade * strength);
    float coverage = shadow + emissionAlpha * (1.0 - shadow);
    if (coverage < 0.0005) discard;
    // Premultiplied: the shadow is black, the disk and rings lie over it.
    vec3 colour = emission * max(emissionAlpha, shadow);
    fragColor = vec4(clamp(colour, 0.0, 1.0), clamp(coverage, 0.0, 1.0));
}
