#version 150

// Black hole volume (D-525), ported from GTLAdditions' Heart of the Universe (Dragonators, used with permission).
// A unit sphere scaled to the proxy radius; the fragment shader traces the light through it.
in vec3 Position;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 viewPos;

void main() {
    vec4 v = ModelViewMat * vec4(Position, 1.0);
    viewPos = v.xyz;
    gl_Position = ProjMat * v;
}
