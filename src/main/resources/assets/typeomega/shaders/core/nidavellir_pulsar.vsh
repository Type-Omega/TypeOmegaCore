#version 150
in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 NormalToWorld;
out vec3 normal;
out vec2 flux;
out vec3 localTint;
void main(){
    flux=vec2(UV0.x,1.0-UV0.y);
    normal=normalize(NormalToWorld*Normal);
    localTint=Color.rgb;
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1.);
}
