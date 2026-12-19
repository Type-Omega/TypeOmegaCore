#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ProjMat;
uniform mat4 FieldViewMat;

out vec4 vertexColor;
out vec2 fieldUV;
out vec3 localPosition;
out vec3 viewPosition;
flat out vec3 volumeHalfSize;

void main() {
    vertexColor = Color;
    fieldUV = UV0;
    localPosition = Position;
    volumeHalfSize = vec3(2.35, 6.2, 2.35);
    vec4 viewPos = FieldViewMat * vec4(Position, 1.0);
    viewPosition = viewPos.xyz;
    gl_Position = ProjMat * viewPos;
}
