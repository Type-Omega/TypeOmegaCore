#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 NormalToWorld;
uniform mat4 Parts[32];

out vec2 uv;
out vec3 worldNormal;
out vec3 framePos;
flat out vec4 material;

void main() {
    mat4 part = Parts[gl_InstanceID];
    uv = UV0;
    material = Color;
    vec4 localPos = part * vec4(Position, 1.0);
    framePos = localPos.xyz;
    worldNormal = normalize(NormalToWorld * mat3(part) * Normal);
    gl_Position = ProjMat * ModelViewMat * localPos;
}
