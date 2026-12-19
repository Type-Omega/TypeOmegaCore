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

    float power = smoothstep(0.5, 1.0, Active) * (0.89 + 0.11 * sin(PhaseTime * 3.0));
    vec3 base = texCoord.x < 0.125 ? vec3(0.286, 0.286, 0.349) : vec3(0.698, 0.608, 0.796);
    if (texCoord.x > 0.625) base = vec3(0.286, 0.325, 0.42);
    vec3 color = base * diff + vec3(0.73, 0.81, 0.96) * spec;
    color += vec3(0.17, 0.22, 0.36) * fresnel;
    if (texCoord.x > 0.625) {
        color += vec3(0.09, 0.25, 0.49) * power * (0.85 + 0.15 * ThermalLoad);
    } else if (texCoord.x > 0.375) {
        color = mix(vec3(0.42, 0.46, 0.61), vec3(0.78, 0.93, 1.0), Active);
    }
    fragColor = vec4(color, 1.0);
}
