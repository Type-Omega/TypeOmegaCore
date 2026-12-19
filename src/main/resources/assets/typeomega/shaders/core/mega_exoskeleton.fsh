#version 150

uniform float Exposure;
uniform float PhaseTime;
uniform float Load;

in vec2 uv;
in vec3 worldNormal;
in vec3 framePos;
flat in vec4 material;

out vec4 fragColor;

void main() {
    vec3 n = normalize(worldNormal);
    float shade = 0.60 * n.x * n.x + 0.80 * n.z * n.z + (n.y < 0.0 ? 0.50 : 1.0) * n.y * n.y;
    vec3 hull = material.rgb * shade * Exposure;

    // Continuous spatial pulse wave across the exoskeleton shell
    float dist = (0.65 * length(framePos) + dot(framePos, vec3(0.25, 0.35, -0.20))) / 45.0;
    float wave = pow(0.5 + 0.5 * sin(6.283185 * (PhaseTime * (0.25 + 0.65 * Load) - dist)), 4.0);
    float emissiveMask = step(0.5, material.a);
    vec3 glow = material.rgb * emissiveMask * (0.45 + 0.75 * wave * Load);

    fragColor = vec4(min(hull * (1.0 - 0.6 * emissiveMask) + glow, vec3(1.0)), 1.0);
}
