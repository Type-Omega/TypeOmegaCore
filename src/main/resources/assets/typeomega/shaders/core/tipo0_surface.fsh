#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform vec3 Lighting; // real probe, sky brightness, active emission
in vec2 surfaceUV;
in vec2 material;
in vec3 worldNormal;
in vec3 probePosition;
out vec4 fragColor;
// Sky/block probe: 17 Y slices packed horizontally, Z vertical. Hardware bilinear X/Z, mix Y.
vec2 probe(vec3 point) {
    vec3 grid = clamp(point / 8.0 + vec3(8.0), vec3(0.0), vec3(16.0));
    float y = floor(grid.y);
    vec2 uv = (vec2(grid.x + 17.0*y, grid.z)+0.5)/vec2(289.0,17.0);
    return mix(texture(Sampler2,uv).rg,texture(Sampler2,uv+vec2(min(1.0,16.0-y)/17.0,0.0)).rg,fract(grid.y));
}
void main() {
    vec3 base = texture(Sampler0, surfaceUV).rgb;
    vec3 luminous = texture(Sampler1, surfaceUV).rgb;
    vec2 skyBlock = Lighting.x > 0.5 ? probe(probePosition) : vec2(0.0,1.0);
    float light = max(skyBlock.r, skyBlock.g * Lighting.y);
    vec3 n = normalize(worldNormal);
    float shape = clamp(0.78 + 0.20*n.y + 0.08*n.x - 0.04*n.z,0.52,1.0);
    float surface = (0.085 + 0.915*light)*mix(1.0,shape,0.75+0.25*material.r);
    float emissiveWeight = clamp(material.g*16.0,0.0,1.0)*Lighting.z;
    // No fullscreen bloom; emission raises only vertices whose actual material mask is non-black.
    fragColor = vec4(max(base*surface,luminous*emissiveWeight),1.0);
}
