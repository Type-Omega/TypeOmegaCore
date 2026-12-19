#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;

uniform mat4 ProjMat;
uniform mat4 FieldViewMat;
uniform mat3 NormalMat;

out vec2 materialUV;
out vec4 tint;
out vec3 viewNormal;
out vec3 viewPosition;

void main() {
    materialUV = UV0;
    tint = Color;
    viewNormal = NormalMat * Normal;
    vec4 view = FieldViewMat * vec4(Position, 1.0);
    viewPosition = view.xyz;
    gl_Position = ProjMat * view;
}
