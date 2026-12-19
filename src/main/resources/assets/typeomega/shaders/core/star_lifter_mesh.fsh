#version 150

uniform mat4 ProjMat;
uniform vec3 StarView;
uniform vec3 Accent;
uniform float Time;
uniform float Load;

in vec2 materialUV;
in vec4 tint;
in vec3 viewNormal;
in vec3 viewPosition;

out vec4 fragColor;

void main() {
    vec3 n = normalize(viewNormal);
    vec3 v = abs(ProjMat[3][3]) > 0.5 ? vec3(0.0, 0.0, 1.0) : normalize(-viewPosition);
    vec3 l = normalize(StarView - viewPosition);
    vec3 key = normalize(vec3(-0.45, 0.75, 0.60));
    float nv = clamp(dot(n, v), 0.0, 1.0);
    float u = materialUV.x;
    float phase = materialUV.y;
    float bevel = step(0.30, u);
    float rail = step(0.5, u);
    float across = clamp((u - mix(0.12, 0.32, bevel)) * 10.0, 0.0, 1.0);
    float sector = fract(phase * 48.0);
    float joint = smoothstep(0.01, 0.07, min(sector, 1.0 - sector));
    float inset = smoothstep(0.10, 0.18, across) * (1.0 - smoothstep(0.82, 0.90, across));
    float gold = max(bevel, 1.0 - inset);
    vec3 alloy = mix(vec3(0.024, 0.053, 0.095), vec3(0.78, 0.43, 0.13), gold);
    vec3 reflected = reflect(-v,n);
    float strip = pow(max(0.0, 1.0 - abs(reflected.y - 0.32)), 14.0);
    float rim = pow(1.0 - nv, 3.5);
    float spec = pow(max(dot(reflected,key),0.0), 42.0);
    vec3 light = alloy * (0.21 + 0.70 * max(dot(n,key),0.0) + strip * 1.7);
    light += vec3(1.0,0.57,0.19) * (0.32 * max(dot(l,n),0.0) + pow(max(dot(reflected,l),0.0),18.0));
    light = (light + spec + rim * vec3(0.34,0.54,0.79)) * (0.28 + joint * 0.72);
    float packet = pow(0.5 + 0.5 * cos(37.699112 * phase - Time * 2.3), 7.0);
    float lane = exp(-abs(across - 0.5) * 14.0) * (1.0 - bevel);
    float dash = smoothstep(0.03,0.15,fract(phase * 144.0));
    light += Accent * lane * dash * (0.5 + Load * (0.7 + packet));
    vec3 glass = mix(Accent, vec3(0.93,1.0,1.0), 0.19 + 0.48 * packet);
    light = mix(light, glass * (0.75 + Load * (0.42 + packet)), rail);
    float vent = smoothstep(0.32, 0.46, abs(fract(phase * 192.0) - 0.5));
    float band = 1.0 - smoothstep(0.14, 0.24, abs(across - 0.58));
    light *= 1.0 - 0.65 * vent * band * (1.0 - rail);
    light += vec3(0.85, 0.53, 0.15) * exp(-abs(across - .18) * 60.0) * joint;
    fragColor = vec4(pow(clamp(light, 0.0, 1.0), vec3(0.65)) * tint.rgb, 1.0);
}
