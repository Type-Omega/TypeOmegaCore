#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ProjMat;
uniform mat4 FieldViewMat;

out vec3 localPosition;
out vec3 viewPosition;
out vec4 tint;
out vec2 effectUV;

void main() {
    localPosition = Position;
    tint = Color;
    effectUV = UV0;
    vec4 view = FieldViewMat * vec4(Position, 1.0);
    viewPosition = view.xyz;
    gl_Position = ProjMat * view;
}
