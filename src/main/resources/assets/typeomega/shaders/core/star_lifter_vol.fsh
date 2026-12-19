#version 150

uniform mat4 ProjMat;
uniform mat4 FieldViewMat;
uniform mat4 InverseFieldViewMat;
uniform vec3 LocalEye;
uniform float Time;
uniform float Load;
uniform float StarRadius;
uniform float Temperature;
uniform int Kind;

in vec3 localPosition;
in vec3 viewPosition;
in vec4 tint;
in vec2 effectUV;

out vec4 fragColor;

float hash31(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

float valueNoise(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash31(i), hash31(i + vec3(1,0,0)), f.x),
                   mix(hash31(i + vec3(0,1,0)), hash31(i + vec3(1,1,0)), f.x), f.y),
               mix(mix(hash31(i + vec3(0,0,1)), hash31(i + vec3(1,0,1)), f.x),
                   mix(hash31(i + vec3(0,1,1)), hash31(i + vec3(1,1,1)), f.x), f.y), f.z);
}

vec2 sphereRange(vec3 eye, vec3 dir, float r) {
    float b = dot(eye, dir);
    float disc = r * r - dot(cross(eye, dir), cross(eye, dir));
    if (disc <= 0.0) return vec2(1.0, -1.0);
    float s = sqrt(disc);
    return vec2(max(0.0, -b - s), -b + s);
}

vec2 boxRange(vec3 eye, vec3 dir, float halfSize) {
    vec3 signDir = step(vec3(0.0), dir) * 2.0 - 1.0;
    vec3 inv = signDir / max(abs(dir), vec3(0.00001));
    vec3 u = (-vec3(halfSize) - eye) * inv;
    vec3 v = ( vec3(halfSize) - eye) * inv;
    vec3 nearT = min(u, v);
    vec3 farT = max(u, v);
    return vec2(max(0.0, max(nearT.x, max(nearT.y, nearT.z))), min(farT.x, min(farT.y, farT.z)));
}

float depthAt(vec3 p) {
    vec4 clip = ProjMat * FieldViewMat * vec4(p, 1.0);
    return clamp(0.5 + 0.5 * clip.z / clip.w, 0.0, 1.0);
}

void main() {
    bool ortho = abs(ProjMat[3][3]) > 0.5;
    vec3 eye = ortho
        ? (InverseFieldViewMat * vec4(viewPosition.xy, 12.0, 1.0)).xyz
        : LocalEye;
    vec3 dir = ortho ? normalize(-InverseFieldViewMat[2].xyz) : normalize(localPosition - eye);
    if (ortho) eye -= dir * (dot(eye, dir) + 64.0);
    gl_FragDepth = gl_FragCoord.z;
    if (Kind == 5) {
        vec2 panel = abs(effectUV - 0.5);
        float edge = max(panel.x, panel.y);
        float sweep = dot(localPosition, vec3(0.13, 0.19, -0.075)) - Time * 1.6;
        float pulse = pow(0.5 + 0.5 * cos(sweep), 9.0);
        float rail = 1.0 - smoothstep(0.025, 0.07, abs(edge - 0.40));
        float window = 1.0 - smoothstep(0.04, 0.13, min(panel.x, panel.y));
        float seam = 1.0 - smoothstep(0.32, 0.42, edge);
        float nodes = step(0.83, hash31(floor(localPosition * 0.999 + 0.5)));
        float illumination = 0.035 + 0.055 * Load + 0.18 * pulse;
        float radial = length(localPosition);
        float spine = abs(fract((radial - 0.7) / 4.5) - 0.5) * 4.5;
        float trace = exp(-spine * 4.0) * (0.62 + 0.35 * pulse);
        float hot = 1.0 - smoothstep(0.08, 0.30, spine);
        float flare = pow(0.5 + 0.5 * cos(sweep * 1.5), 14.0);
        float a = min(0.98, trace + rail * illumination + 0.25 * flare
                    + nodes * window * seam * (0.24 + 0.38 * pulse));
        vec3 color = mix(tint.rgb, vec3(0.85, 0.98, 1.0), pulse * 0.38 + hot * 0.4);
        fragColor = vec4(color * a, a);
        return;
    }
    if (Kind == 1 || Kind == 2 || Kind == 4) {
        vec2 shadow = sphereRange(eye, dir, StarRadius * 0.97);
        float opacity = 1.0;
        if (shadow.y > shadow.x && distance(localPosition, eye) > shadow.x) {
            opacity *= 1.0 - smoothstep(StarRadius * 0.88, StarRadius * 0.97,
                                       StarRadius * 1.85 - length(cross(eye, dir)));
        }
        if (Kind == 4) {
            float phase = effectUV.x * 6.2831853;
            float v = effectUV.y;
            float wave = sin(12.0 * phase - Time * 3.0);
            float braid = v - 0.46 * wave;
            float pulse = pow(0.5 + 0.5 * cos(18.0 * phase - Time * 5.0), 6.0);
            float thread = exp(-70.0 * braid * braid);
            float glow = exp(-3.8 * v * v);
            float a = opacity * (1.0 - smoothstep(0.70, 1.0, abs(v)))
                    * (0.50 + 0.50 * Load) * min(1.0, thread + glow * (0.65 + pulse));
            vec3 plasma = mix(tint.rgb, vec3(1.0, 0.96, 0.81), 0.72 * thread + 0.25 * pulse);
            fragColor = vec4(plasma * a, a);
            return;
        }
        if (Kind == 1) {
            float r = length(effectUV);
            float sparkle = pow(max(0.0, 1.0 - r), 2.5);
            opacity *= (0.38 + 0.62 * pow(0.5 + 0.5 * sin(Time * 3.0 + localPosition.x), 3.0))
                     * (0.6 * exp(-r * r * 16.0) + 0.4 * sparkle) * (1.0 - smoothstep(0.65, 1.0, r));
        } else {
            float pulse = pow(0.5 + 0.5 * cos(effectUV.x * 31.4159 - Time * 4.2), 7.0);
            float strand = abs(effectUV.y);
            float envelope = smoothstep(0.0, 0.10, effectUV.x)
                           * (1.0 - smoothstep(0.85, 1.0, effectUV.x));
            opacity *= envelope * (0.36 + 0.64 * pulse)
                     * exp(-strand * strand * 6.0) * (1.0 - smoothstep(0.65, 1.0, strand));
        }
        float alpha = tint.a * opacity * Load;
        fragColor = vec4(tint.rgb * alpha, alpha);
        return;
    }

    float bound = min(Kind == 0 ? 1.28 : 1.74, 22.9 / StarRadius);
    vec2 box = boxRange(eye, dir, StarRadius * 1.75);
    vec2 ray = sphereRange(eye, dir, StarRadius * bound);
    ray = vec2(max(box.x, ray.x), min(box.y, ray.y));
    if (ray.y <= ray.x) discard;
    vec3 light = vec3(0.0);
    float transmission = 1.0;
    float first = ray.x;
    float stride = (ray.y - ray.x) / 32.0;
    for (int i = 0; i < 32; ++i) {
        float t = ray.x + (float(i) + 0.5) * stride;
        vec3 p = (eye + t * dir) / StarRadius;
        float r = length(p);
        float flow = valueNoise(p * 4.8 + vec3(0.0, -Time * 0.13, Time * 0.081));
        float cells = valueNoise(p * 11.0 + flow * 1.8 + vec3(Time * 0.18, 0.0, 0.0));
        float density;
        vec3 source;
        if (Kind == 0) {
            float grain = valueNoise(p * 34.0 + cells * 2.6 + flow + Time * 0.12);
            float surface = r + (flow - 0.5) * 0.15 + (cells - 0.5) * 0.07;
            float core = 1.0 - smoothstep(0.91, 1.04, surface);
            float corona = exp(-abs(surface - 1.0) * 12.0) * smoothstep(0.33, 0.80, flow);
            density = core * 7.5 + corona * 1.4;
            source = mix(vec3(1.0, 0.135, 0.012), vec3(1.0, 0.99, 0.83),
                         smoothstep(0.21, 0.68, cells * 0.50 + flow * 0.25 + grain * 0.25));
            source += vec3(0.0, 0.14, 0.07) * smoothstep(0.55, 0.88, grain);
        } else {
            float veil = exp(-abs(r - 1.09 - (flow - 0.5) * 0.29) * 6.0);
            float strand = sin(19.0 * p.y + flow * 17.0 + cells * 3.0 - Time);
            float loops = pow(0.5 + 0.5 * strand, 9.0);
            density = veil * (0.27 + 3.8 * loops) * smoothstep(0.22, 0.78, flow)
                    * smoothstep(0.92, 1.17, r) * (1.0 - smoothstep(min(1.18, bound - 0.08), bound, r));
            source = mix(vec3(1.0, 0.18, 0.025), vec3(1.0, 0.78, 0.32), loops);
        }
        float alpha = 1.0 - exp(-density * stride / StarRadius);
        if (transmission > 0.95) first = t;
        light += transmission * alpha * source;
        transmission *= 1.0 - alpha;
        if (transmission < 0.012) break;
    }
    float alpha = 1.0 - transmission;
    if (alpha < 0.004) discard;
    gl_FragDepth = depthAt(eye + first * dir);
    float hot = smoothstep(5800.0, 12000.0, Temperature);
    vec3 stellar = mix(light, light.bgr * vec3(0.88, 1.2, 1.0), hot);
    stellar.gb *= mix(0.46, 1.0, smoothstep(2500.0, 5800.0, Temperature));
    fragColor = vec4(stellar, alpha);
}
