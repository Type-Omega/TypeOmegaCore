#version 150

uniform float PhaseTime;
uniform float Load;
uniform int Kind;
uniform int Detail;
uniform float Gain;

in vec4 vertexColor;
in vec2 flowUV;

out vec4 fragColor;

void main() {
    float edge = exp(-flowUV.y * flowUV.y * 6.5);
    float core = exp(-flowUV.y * flowUV.y * 80.0);
    float speed = 0.65 + 1.35 * clamp(Load, 0.0, 1.0);
    float density = 0.72;

    if (Kind == 0) {
        // Arc: smooth traveling ripple along structural rings
        density = 0.70 + 0.22 * sin(flowUV.x * 0.65 - PhaseTime * 1.15 * speed);
    } else if (Kind == 1) {
        // Feed: directional energy packets
        float pitch = Detail != 0 ? 2.8 : 5.6;
        float packet = fract((flowUV.x - PhaseTime * 6.5 * speed) / pitch);
        density = 0.40 + 0.55 * pow(max(0.0, 1.0 - abs(packet - 0.5) * 2.0), 5.0);
    } else if (Kind == 2) {
        // Channel: dual-harmonic thermal/coolant flow
        float wave = 0.5 + 0.5 * sin(flowUV.x * 1.3 - PhaseTime * 2.6 * speed);
        density = 0.52 + 0.42 * pow(wave, 2.0);
    } else {
        // Wave: high-contrast pulse crest
        float crest = 0.5 + 0.5 * sin(flowUV.x * 0.9 - PhaseTime * 4.0 * speed);
        density = 0.30 + 0.70 * pow(crest, 4.0);
    }

    float alpha = vertexColor.a * edge * density * Gain;
    if (alpha < 0.004) discard;
    vec3 color = mix(vertexColor.rgb, vec3(1.0), core * 0.45);
    fragColor = vec4(color * Gain, clamp(alpha, 0.0, 1.0));
}
