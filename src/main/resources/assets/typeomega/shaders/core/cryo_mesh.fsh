#version 150

in vec2 texCoord;
in vec3 viewNormal;
in vec3 viewPos;

uniform float PhaseTime;
uniform float ThermalLoad;
uniform float Active;

out vec4 fragColor;

void main() {
    vec3 N = normalize(viewNormal);
    vec3 V = normalize(-viewPos);
    vec3 L = normalize(vec3(0.45, 0.85, 0.35));
    vec3 H = normalize(L + V);

    float diff = 0.28 + 0.72 * max(dot(N, L), 0.0);
    float spec = pow(max(dot(N, H), 0.0), 32.0) * 0.65;
    float fresnel = pow(1.0 - clamp(abs(dot(N, V)), 0.0, 1.0), 2.8);

    vec3 metalAlbedo = vec3(0.14, 0.18, 0.24);
    vec3 cherenkovRim = vec3(0.08, 0.68, 1.0) * fresnel * (0.55 + 0.45 * Active);
    vec3 color = metalAlbedo * diff + vec3(0.55, 0.78, 0.95) * spec + cherenkovRim;

    if (texCoord.x >= 0.5) {
        float pulse = 0.55 + 0.45 * sin((texCoord.y * 10.0) - PhaseTime * 2.8);
        vec3 cobalt = vec3(0.02, 0.28, 0.85);
        vec3 cyan = vec3(0.12, 0.78, 1.0);
        vec3 hot = vec3(0.75, 0.97, 1.0);
        vec3 emissive = mix(cobalt, cyan, pulse);
        emissive = mix(emissive, hot, clamp(ThermalLoad * 0.65 * pulse, 0.0, 1.0));
        color = mix(color, emissive * (0.65 + 0.55 * Active), 0.88);
    }

    fragColor = vec4(clamp(color, vec3(0.0), vec3(1.0)), 1.0);
}
