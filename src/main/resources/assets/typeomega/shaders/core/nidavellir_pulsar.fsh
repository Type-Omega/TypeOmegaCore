#version 150
uniform sampler2D Sampler0;
uniform float Load;
uniform float PhaseTime;
uniform float Exposure;
in vec3 normal;
in vec2 flux;
in vec3 localTint;
out vec4 fragColor;
void main(){
    float phi=6.2831853*PhaseTime/6.;
    float pulse=pow(max(0.,cos(phi-3.53429)),6.)*clamp(Load,0.,1.);
    vec2 uv=flux;
    uv.x+=.013*sin(6.2831853*flux.y*3.+phi);
    vec2 dx=dFdx(uv),dy=dFdy(uv);
    vec3 crust=textureGrad(Sampler0,vec2(fract(uv.x),uv.y),dx,dy).rgb;
    float jet=pow(abs(normalize(normal).y),32.);
    vec3 light=mix(crust*crust,localTint*localTint,.035);
    light*=1.25+(.49+.3*jet)*pulse;
    light+=vec3(.14,.52,.86)*jet*(.2+pulse);
    fragColor=vec4(pow(vec3(1.)-exp(-light*max(Exposure,.05)),vec3(.454545)),1.);
}
