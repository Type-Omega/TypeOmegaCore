#version 150

in vec3 Position;
in vec2 UV0;
in vec3 Normal;

uniform mat4 ProjMat;
uniform mat4 FieldViewMat;
uniform mat3 NormalMat;

out vec2 texCoord;
out vec3 viewNormal;
out vec3 viewPos;

void main() {
    texCoord = UV0;
    vec4 vp = FieldViewMat * vec4(Position, 1.0);
    viewPos = vp.xyz;
    viewNormal = normalize(NormalMat * Normal);
    gl_Position = ProjMat * vp;
}
