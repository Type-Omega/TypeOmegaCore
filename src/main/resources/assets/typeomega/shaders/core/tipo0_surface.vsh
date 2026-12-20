#version 150
in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 PartToWorld;
uniform vec3 ProbeOffset;
out vec2 surfaceUV;
out vec2 material;
out vec3 worldNormal;
out vec3 probePosition;
void main() {
    surfaceUV = UV0;
    material = Color.rg;
    worldNormal = mat3(PartToWorld) * Normal;
    probePosition = (PartToWorld * vec4(Position, 1.0)).xyz + ProbeOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
