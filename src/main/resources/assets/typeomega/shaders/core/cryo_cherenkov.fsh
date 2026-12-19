#version 150

in vec4 vertexColor;
in vec2 fieldUV;
in vec3 localPosition;
in vec3 viewPosition;
flat in vec3 volumeHalfSize;

uniform float PhaseTime;
uniform float Visibility;
uniform float ThermalLoad;
uniform int Kind;
uniform mat4 FieldViewMat;
uniform mat4 InverseFieldViewMat;
uniform mat4 ProjMat;
uniform vec3 LocalEye;

out vec4 fragColor;

float hash(vec2 x) {
    return fract(sin(dot(x, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 x) {
    vec2 i = floor(x), f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
        mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

float fbm(vec2 x) {
    float f = 0.55 * noise(x);
    x = mat2(0.8, -0.6, 0.6, 0.8) * x * 2.13;
    f += 0.28 * noise(x);
    x = mat2(0.8, -0.6, 0.6, 0.8) * x * 2.07;
    return f + 0.14 * noise(x);
}

// Trilinear value noise without a privileged viewing axis or texture slices.
float vortexNoise(vec3 p) {
    vec3 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    vec4 corners = dot(i, vec3(1.0, 57.0, 113.0)) + vec4(0.0, 57.0, 113.0, 170.0);
    vec4 a = fract(sin(corners) * 43758.5453);
    vec4 b = fract(sin(corners + 1.0) * 43758.5453);
    vec4 x = mix(a, b, f.x);
    return mix(mix(x.x, x.y, f.y), mix(x.z, x.w, f.y), f.z);
}

void main() {
    gl_FragDepth = gl_FragCoord.z;
    vec3 color = vertexColor.rgb;
    float alpha = vertexColor.a;
    float cycle = mod(PhaseTime, 8.0);
    float pulse = smoothstep(1.5, 3.0, cycle) * (1.0 - smoothstep(5.8, 8.0, cycle));

    if (Kind == 0) {
        bool ortho = abs(ProjMat[3][3]) > 0.5;
        vec3 eye = ortho
            ? (InverseFieldViewMat * vec4(viewPosition.xy, 12.0, 1.0)).xyz
            : LocalEye;
        vec3 ray = localPosition - eye;
        float exitDistance = length(ray);
        if (exitDistance < 1e-5) discard;
        vec3 direction = ray / exitDistance;
        vec3 reciprocal = mix(vec3(-1.0), vec3(1.0), greaterThanEqual(direction, vec3(0.0)))
            / max(abs(direction), vec3(0.000001));
        vec3 nearAxis = min((-volumeHalfSize - eye) * reciprocal, (volumeHalfSize - eye) * reciprocal);
        float entry = max(0.0, max(max(nearAxis.x, nearAxis.y), nearAxis.z));
        if (entry >= exitDistance) discard;

        int steps = 24;
        float stepSize = (exitDistance - entry) / float(steps);
        vec4 volume = vec4(0.0);
        vec3 firstPoint = vec3(0.0);
        bool hit = false;

        for (int sampleIndex = 0; sampleIndex < 24; sampleIndex++) {
            vec3 q = eye + direction * (entry + (float(sampleIndex) + 0.5) * stepSize);
            float axial = abs(q.y) / volumeHalfSize.y;
            vec3 flow = q * 0.65 + vec3(PhaseTime * 0.12, -PhaseTime * 0.42, PhaseTime * 0.08);
            float turbulence = 0.64 * vortexNoise(flow) + 0.36 * vortexNoise(flow * 2.13 + vec3(6.1, 2.9, 7.3));

            float pinch = 1.0 - 0.18 * sin(axial * 3.14159);
            float radius = (1.65 * pinch) + (turbulence - 0.48) * 0.42;
            float radial = length(q.xz) / max(radius, 0.2);
            float envelope = (1.0 - smoothstep(0.55, 1.05, radial)) * (1.0 - smoothstep(0.80, 1.0, axial));
            if (envelope < 0.005) continue;
            if (!hit) {
                firstPoint = q;
                hit = true;
            }

            float fine = noise(vec2(q.x - q.z * 0.81, q.y + q.z * 0.67) * 1.15 + vec2(turbulence * 2.0, PhaseTime * 0.25));
            float cloud = smoothstep(0.24, 0.80, turbulence) * (0.35 + 0.65 * fine);
            float curl = atan(q.z, q.x) * 4.0 + q.y * 1.4 + turbulence * 6.0 - PhaseTime * 1.35;
            float filament = pow(0.5 + 0.5 * sin(curl), 12.0) * smoothstep(0.22, 0.65, turbulence);
            float coreGlow = exp(-radial * radial * 3.2);

            vec3 cobalt = vec3(0.015, 0.14, 0.68);
            vec3 cyan = vec3(0.04, 0.62, 0.96);
            vec3 ionizing = vec3(0.68, 0.96, 1.0);

            vec3 cherenkov = cobalt * 0.55;
            cherenkov += mix(cobalt, cyan, fine) * cloud * (1.35 + 0.45 * ThermalLoad);
            cherenkov += ionizing * filament * (0.35 + 0.65 * coreGlow) * 1.15;
            cherenkov += cyan * coreGlow * (0.28 + 0.32 * ThermalLoad);

            float sampleAlpha = 1.0 - exp(-envelope * (0.48 + cloud * 0.72) * stepSize * 0.95);
            volume.rgb += (1.0 - volume.a) * cherenkov * sampleAlpha;
            volume.a += (1.0 - volume.a) * sampleAlpha;
            if (volume.a > 0.985) break;
        }

        if (volume.a < 0.006) discard;
        color = volume.rgb / max(volume.a, 0.001);
        alpha = volume.a;
        vec4 clip = ProjMat * FieldViewMat * vec4(firstPoint, 1.0);
        gl_FragDepth = clamp(clip.z / clip.w * 0.5 + 0.5, 0.0, 1.0);
    } else if (Kind == 1) {
        float r = length(fieldUV);
        if (r > 1.0) discard;
        float soft = exp(-r * r * 7.0);
        float core = exp(-r * r * 50.0);
        alpha *= soft + core * 0.7;
        color *= 0.85 + 0.12 * sin(PhaseTime * 0.8 + vertexColor.r * 31.0);
    } else if (Kind == 2) {
        float soft = exp(-fieldUV.y * fieldUV.y * 5.0) * (1.0 - smoothstep(0.75, 1.0, abs(fieldUV.y)));
        alpha *= soft * (0.86 + 0.14 * sin(fieldUV.x * 0.15 - PhaseTime * 0.8));
        color *= 0.85 + pulse * 0.12;
    } else {
        float x = fieldUV.x * 6.28318;
        float t = fieldUV.y;
        float turbulence = fbm(vec2(x * 1.3, t * 9.0 - PhaseTime * 0.28));
        float fil = pow(max(0.5 + 0.5 * sin(x * 3.0 + t * 13.0 - PhaseTime * 0.85 + turbulence * 2.6), 0.0), 9.0);
        float wisps = smoothstep(0.32, 0.80, turbulence);
        color = mix(vec3(0.03, 0.24, 0.78), vec3(0.28, 0.82, 1.0), fil);
        alpha = (fil * 0.18 + wisps * 0.09) * pow(max(0.0, sin(t * 3.14159)), 1.4);
    }

    alpha *= Visibility;
    if (alpha < 0.002) discard;

    // Linear-to-sRGB transfer before premultiplied scattering composition.
    color = max(color, vec3(0.0));
    color = mix(color * 12.92, 1.055 * pow(color, vec3(1.0 / 2.4)) - 0.055, step(vec3(0.0031308), color));
    fragColor = vec4(color * alpha, Kind == 0 ? alpha : 0.0);
}
