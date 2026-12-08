#version 150

// Megastructure effects (D-316). Modes:
//   0 star photosphere   1 (unused)   2 prominence ribbon   3 jet   4 force field / shell   5 accretion disk
//   6 event horizon   7 glow billboard (corona, bloom, photon ring)   8 particle   9 beam   10 planet
//   11 photon sphere   12 lensed halo billboard   13 spaghettification stream   14 neutron star crust
//   15 dipole field arc   16 gravity well grid   17 orbiting particle   18 pixel planet   19 pixel ring   20 milky way band
//   21 photosphere (D-526)   23 surface fire   24 flare   25 neutron star polar outburst
// Additive modes write premultiplied colour with alpha 1 (blend: src alpha, one).
uniform float Time;
uniform float Mode;
uniform vec4 ColorA;
uniform vec4 ColorB;
uniform vec4 Params;
uniform vec4 Params2;
uniform vec4 Shape;
uniform float Gain;

in vec3 objPos;
in vec3 objNormal;
in vec3 viewPos;
in vec3 viewNormal;
in vec3 viewVel;
in vec2 uv;
in float fade;

out vec4 fragColor;

#moj_import <typeomega:mega_noise.glsl>

float facing() {
    return clamp(abs(dot(normalize(viewNormal), normalize(-viewPos))), 0.0, 1.0);
}

// Facing from screen derivatives, for meshes built in place (tubes along a curve carry no normal).
float facingD() {
    vec3 n = normalize(cross(dFdx(viewPos), dFdy(viewPos)));
    return clamp(abs(dot(n, normalize(-viewPos))), 0.0, 1.0);
}

// Disk colour by share of the way out: white-hot, ColorA, the middle colour, ColorB at the rim.
vec3 diskColour(float t, vec3 mid) {
    vec3 white = vec3(1.0, 0.98, 0.94);
    if (t < 0.12) return mix(white, ColorA.rgb, t / 0.12);
    if (t < 0.45) return mix(ColorA.rgb, mid, (t - 0.12) / 0.33);
    return mix(mid, ColorB.rgb, (t - 0.45) / 0.55);
}


float sq(float x) {
    return x * x;
}
// ------------------------------------------------------------------ modes

vec3 star() {
    // EN: Params = (brightness, granule density, spot coverage, seed). Limb darkening I(mu) = 1 - 0.6(1 - mu)
    // - 0.2(1 - mu)^2 (solar quadratic law); the limb also reddens (ColorB), as the light comes from higher, cooler gas.
    // PT: Params = (brilho, densidade de grânulos, cobertura de manchas, semente). Escurecimento de limbo pela lei
    // quadrática solar; o limbo também avermelha (ColorB), porque a luz vem de gás mais alto e mais frio.
    // ZH: Params =（亮度、米粒密度、黑子覆盖率、种子）。临边昏暗采用太阳二次定律；临边也偏红（ColorB），因为光来自更高更冷的气体。
    vec3 n = normalize(objPos);
    float mu = facing();
    // Granules (two octaves, the fine one boiling faster) inside supergranule cells, both with dark lanes.
    vec2 w = worley(n * Params.y, Time * 0.35);
    vec2 w2 = worley(n * Params.y * 2.3 + vec3(5.1), Time * 0.6);
    vec2 sg = worley(n * Params.y * 0.28 + vec3(2.7), Time * 0.05);
    float granule = smoothstep(0.0, 0.5, w.y - w.x) * 0.65 + smoothstep(0.0, 0.5, w2.y - w2.x) * 0.35;
    float network = smoothstep(0.0, 0.12, sg.y - sg.x);
    float coarse = fbm(n * 3.1 + vec3(Time * 0.015));
    float limb = 1.0 - 0.6 * (1.0 - mu) - 0.2 * (1.0 - mu) * (1.0 - mu);
    vec3 col = mix(ColorB.rgb, ColorA.rgb, pow(max(mu, 0.0), 0.3));
    col *= limb * (0.8 + 0.24 * granule) * (0.9 + 0.1 * network) * (0.9 + 0.2 * coarse);
    // Sunspots: umbra and penumbra where a slow noise peaks, in two belts either side of the equator.
    float belt = smoothstep(0.75, 0.15, abs(abs(n.y) - 0.3));
    float s = noise(n * 6.0 + vec3(Params.w * 13.1, Time * 0.004, 0.0)) * belt;
    float cut = 1.0 - Params.z * 0.35;
    float umbra = smoothstep(cut + 0.1, cut + 0.14, s), pen = smoothstep(cut + 0.02, cut + 0.1, s);
    col *= 1.0 - 0.3 * pen - 0.5 * umbra;
    // Faculae: bright network near the limb; the disc centre runs hot towards white.
    col += ColorA.rgb * 0.35 * smoothstep(0.55, 0.85, coarse) * (1.0 - network * 0.5) * pow(max(1.0 - mu, 0.0), 1.5);
    // The disc centre runs hot towards white, as an overexposed photosphere does.
    col = mix(col, vec3(1.0, 0.97, 0.88), pow(max(mu, 0.0), 2.0) * 0.45);
    return col * Params.x;
}

vec3 star2() {
    // EN: Photosphere (D-526), after a study of how Stellaris layers its stars, written from scratch. Params =
    // (brightness, granule density, spot coverage, seed). A three-octave noise field run through a slowly moving sine
    // gives closed bands that drift: the plasma "boils"; hot light sits in the troughs and a darker crust between.
    // The rim brightens instead of darkening, so the disc reads as glowing gas and blends into the surface fire.
    // PT: Fotosfera (D-526), após estudar como o Stellaris monta as estrelas, escrita do zero. Params = (brilho,
    // densidade de grânulos, cobertura de manchas, semente). Um ruído em três oitavas passado por uma senoide que anda
    // devagar forma faixas fechadas que se deslocam: o plasma "ferve"; a luz quente fica nos vales e uma crosta mais
    // escura entre eles. A borda clareia em vez de escurecer, então o disco parece gás brilhando e se funde com o fogo
    // da superfície.
    // ZH: 光球层（D-526），研究 Stellaris 恒星的分层方式后从零编写。Params =（亮度、米粒密度、黑子覆盖率、种子）。三个倍频的噪声经过缓慢移动的
    // 正弦函数，形成漂移的闭合条带：等离子体在"沸腾"；热光位于波谷，其间是较暗的外壳。边缘变亮而非变暗，使圆盘看起来像发光的气体，并与表面火焰融为一体。
    vec3 n = normalize(objPos);
    float mu = facing();
    vec3 sd = vec3(Params.w * 3.7, 0.0, 0.0);
    float k = Params.y / 30.0 * 2.3;
    float field = (noise(n * 1.6 * k + sd) - 0.5) + (noise(n * 6.4 * k + sd) - 0.5) * 0.7
        + (noise(n * 12.8 * k + sd) - 0.5) * 0.45;
    float wave = sin((field + Time * 0.05) * 13.0);
    float hot = pow(clamp(-wave, 0.0, 1.0), 1.4);
    float crust = 0.5 - 0.5 * wave;
    // Fine granules on top, so the cells are not flat.
    vec2 g = worley(n * Params.y * 1.6 + sd, Time * 0.4);
    float gran = smoothstep(0.0, 0.4, g.y - g.x);
    // The crust is a darker shade of the star's own colour (a little towards the limb colour), never brown.
    vec3 crustCol = mix(ColorA.rgb, ColorB.rgb, 0.3);
    vec3 col = crustCol * (0.3 + 0.4 * crust) * (0.8 + 0.3 * gran) + ColorA.rgb * hot * 1.25;
    // Sunspots, as before, so a Params.z star still shows them.
    float belt = smoothstep(0.75, 0.15, abs(abs(n.y) - 0.3));
    float s = noise(n * 6.0 + vec3(Params.w * 13.1, Time * 0.004, 0.0)) * belt;
    float cut = 1.0 - Params.z * 0.35;
    col *= 1.0 - 0.35 * smoothstep(cut + 0.02, cut + 0.1, s) - 0.5 * smoothstep(cut + 0.1, cut + 0.14, s);
    float rim = smoothstep(0.5, 1.0, 1.0 - mu);
    col += col * rim * 2.2;
    col = mix(col, vec3(1.0, 0.97, 0.9), pow(max(mu, 0.0), 4.0) * 0.18);
    return col * Params.x;
}

vec4 surfaceFire() {
    // EN: One flame of the surface fire (mode 23): a soft blob with an eroded edge; fade carries its life curve.
    // PT: Uma chama do fogo de superfície (modo 23): mancha suave com borda corroída; fade traz a curva de vida.
    // ZH: 表面火焰中的一团（模式 23）：边缘被侵蚀的柔和光斑；fade 携带其生命曲线。
    float r = length(objPos.xy);
    if (r > 1.0) discard;
    float erode = fbm(vec3(objPos.xy * 2.2, uv.x * 17.0 + Time * 0.3));
    float a = smoothstep(1.0, 0.15, r + (0.5 - erode) * 0.6) * fade;
    vec3 col = mix(ColorB.rgb, ColorA.rgb, smoothstep(0.9, 0.2, r)) + vec3(1.0) * pow(max(1.0 - r, 0.0), 5.0) * 0.4;
    return vec4(col * a * Params.x, 1.0);
}

vec4 flare() {
    // EN: A flare (mode 24): thin rays round its centre, turning with the sprite; fade carries its life curve.
    // PT: Um flare (modo 24): raios finos em volta do centro, girando com o sprite; fade traz a curva de vida.
    // ZH: 耀斑（模式 24）：围绕中心的细射线，随精灵旋转；fade 携带其生命曲线。
    float r = length(objPos.xy);
    if (r > 1.0) discard;
    float ang = atan(objPos.y, objPos.x);
    float jitter = noise(vec3(ang * 3.0, uv.x * 11.0, 0.0));
    float rays = pow(abs(cos(ang * 3.0 + jitter * 2.0)), 24.0) + 0.5 * pow(abs(cos(ang * 7.0 + 1.3)), 40.0);
    float body = exp(-r * 5.0);
    float a = (rays * smoothstep(1.0, 0.0, r) * 0.8 + body) * fade;
    return vec4(mix(ColorB.rgb, ColorA.rgb, body) * a * Params.x, 1.0);
}

vec4 field() {
    // Params = (brightness, hexes across a radian, pulse speed, pattern: 0 hex, 1 lattice, 2 lit city cells)
    vec3 n = normalize(objNormal);
    float mu = facing();
    float rim = pow(max(1.0 - mu, 0.0), 2.6);
    vec3 w = abs(n);
    w = w / (w.x + w.y + w.z);
    vec3 p = objPos * Params.y;
    vec4 hx = hexCell(p.yz), hy = hexCell(p.zx), hz = hexCell(p.xy);
    float e = hexEdge(hx.xy) * w.x + hexEdge(hy.xy) * w.y + hexEdge(hz.xy) * w.z;
    float cid = hash(vec3(hx.zw, 1.0)) * w.x + hash(vec3(hy.zw, 2.0)) * w.y + hash(vec3(hz.zw, 3.0)) * w.z;
    float line;
    int pattern = int(Params.w + 0.5);
    if (pattern == 1) {
        vec3 g = abs(fract(p * 0.5) - 0.5);
        line = smoothstep(0.42, 0.49, max(max(g.x * w.z + g.x * w.y, g.y * w.x + g.y * w.z), g.z * w.x + g.z * w.y));
    } else line = smoothstep(0.40, 0.49, e);
    float cell = step(0.86, fract(cid * 7.0 + Time * 0.07)) * (0.5 + 0.5 * sin(Time * 2.0 + cid * 40.0));
    // A pulse sweeps over the field from a slowly wandering pole.
    vec3 pole = normalize(vec3(sin(Time * 0.11), cos(Time * 0.07), sin(Time * 0.05 + 1.0)));
    float ph = fract(Time * Params.z);
    float pulse = exp(-sq((dot(n, pole) - (1.0 - 2.0 * ph)) * 9.0)) * (1.0 - ph);
    float shimmer = 0.85 + 0.3 * noise(objPos * 2.0 + vec3(Time * 0.6));
    float i = line * (0.3 + 1.4 * rim) + rim * 0.3 + cell * 0.18 + pulse * (0.5 * line + 0.25);
    vec3 col = mix(ColorA.rgb, ColorB.rgb, rim);
    if (pattern == 2) {
        // Shell worlds: dark plates with warm city lights, bright at the terminator rim.
        float lights = step(0.7, hash(floor(objPos * Params.y * 4.0))) * (1.0 - line);
        col = mix(ColorA.rgb, vec3(1.0, 0.78, 0.45), lights);
        i = line * 0.35 + lights * 0.6 + rim * 0.5 + pulse * 0.2;
    }
    return vec4(col * i * shimmer * Params.x, 1.0);
}

vec4 jet() {
    // Params = (brightness, shock diamonds along the jet, flow speed, turbulence); ColorA hot, ColorB cool.
    // EN: Mach diamonds: standing shocks of an over- or under-expanded nozzle, bright bands that fade downstream.
    // PT: Diamantes de Mach: choques parados de um bocal super ou subexpandido, faixas claras que somem rio abaixo.
    // ZH: 马赫环：过膨胀或欠膨胀喷管的驻激波，向下游逐渐消失的亮带。
    float t = uv.y;
    float mu = facing();
    float body = pow(max(mu, 0.0), 1.8);
    float turb = fbm(vec3(objPos.x * 0.18, t * 18.0 - Time * Params.z, objPos.z * 0.18));
    float diamonds = pow(max(0.5 + 0.5 * cos(t * Params.y * 6.2831853), 0.0), 5.0) * exp(-t * 4.0);
    float heat = exp(-t * 3.0);
    // Hot white-blue at the nozzle, the tint further out, fading to the cool colour at the end.
    vec3 col = mix(ColorB.rgb, ColorA.rgb, heat);
    col = mix(col, vec3(1.0), pow(max(mu, 0.0), 8.0) * heat * 0.6);
    float a = body * mix(1.0, 0.2 + 1.4 * turb, Params.w) * pow(max(1.0 - t, 0.0), 1.2) * smoothstep(0.0, 0.02, t);
    a *= 0.7 + 1.6 * diamonds;
    return vec4(col * a * Params.x, 1.0);
}

vec4 beam() {
    // Params = (brightness, bands along the beam, band speed, flicker)
    float t = uv.y;
    float mu = facing();
    float core = pow(max(mu, 0.0), 3.0);
    float bands = 0.65 + 0.35 * sin(t * Params.y - Time * Params.z);
    float n = noise(vec3(uv.x * 6.0, t * 30.0 - Time * Params.z * 0.5, 0.0));
    vec3 col = mix(ColorA.rgb, vec3(1.0), core * 0.75);
    float ends = smoothstep(0.0, 0.03, t) * smoothstep(1.0, 0.97, t);
    float a = (core * 1.4 + pow(max(mu, 0.0), 0.9) * 0.35) * bands * mix(1.0, 0.7 + 0.6 * n, Params.w) * ends;
    return vec4(col * a * Params.x, 1.0);
}

vec4 prominence() {
    // Ribbon across uv.x, along an arc in uv.y; Params = (brightness, knot density, flow speed, seed)
    float across = 1.0 - abs(uv.x * 2.0 - 1.0);
    float knots = fbm(vec3(uv.y * Params.y - Time * Params.z, uv.x * 2.0, Params.w * 7.0));
    float feet = smoothstep(0.0, 0.12, uv.y) * smoothstep(1.0, 0.88, uv.y);
    float a = pow(max(across, 0.0), 1.6) * (0.3 + 1.2 * knots) * feet;
    return vec4(mix(ColorB.rgb, ColorA.rgb, knots) * a * Params.x, 1.0);
}

vec4 disk() {
    // EN: Thin disk, T ~ r^(-3/4); Keplerian shear (angular speed ~ r^(-3/2)) winds simplex noise into spiral arms;
    // relativistic beaming makes the side that comes towards the camera brighter, by about D^3 with
    // D = 1 + beta cos(angle).
    // PT: Disco fino, T ~ r^(-3/4); o cisalhamento kepleriano (velocidade angular ~ r^(-3/2)) enrola o ruído simplex
    // em braços espirais; o feixe relativístico deixa mais claro o lado que vem para a câmera, por cerca de D^3 com
    // D = 1 + beta cos(ângulo).
    // ZH: 薄盘，T ~ r^(-3/4)；开普勒剪切（角速度 ~ r^(-3/2)）把单纯形噪声卷成旋臂；相对论集束使朝向相机的一侧更亮，约为 D^3，D = 1 + beta cos(角度)。
    // Params = (inner radius / outer, brightness, spin, beaming); ColorA inner, Params2.rgb middle (if .a > 0),
    // ColorB rim.
    vec2 c = (uv - 0.5) * 2.0;
    float r = length(c);
    float rin = Params.x;
    if (r < rin || r > 1.0) discard;
    float t = clamp((r - rin) / max(1.0 - rin, 1e-3), 0.0, 1.0);
    float ang = atan(c.y, c.x) - Time * Params.z * pow(max(r, 0.05), -1.5);
    float sp = ang + log(r / max(rin, 1e-3)) * 2.6;
    float n1 = sfbm(vec3(cos(sp) * 2.2, sin(sp) * 2.2, r * 3.0 - Time * 0.35));
    float n2 = snoise(vec3(cos(sp) * 6.0, sin(sp) * 6.0, r * 9.0 + Time * 0.6));
    float n = clamp(0.55 + 0.55 * n1 + 0.25 * n2, 0.0, 1.5);
    float lanes = 0.7 + 0.3 * sin(r * 60.0 + n1 * 4.0);
    vec3 mid = Params2.a > 0.0 ? Params2.rgb : mix(ColorA.rgb, ColorB.rgb, 0.5);
    vec3 col = diskColour(t, mid);
    float beta = dot(normalize(viewVel + vec3(1e-5)), normalize(-viewPos)) * Params.w * inversesqrt(max(r, 0.05)) * 0.5;
    float boost = pow(max(0.05, 1.0 + beta), 3.0);
    float edge = smoothstep(0.0, 0.06, t) * (1.0 - smoothstep(0.62, 1.0, t));
    float hot = mix(2.2, 0.4, pow(max(t, 0.0), 0.7));
    return vec4(col * n * lanes * boost * hot * edge * Params.y, 1.0);
}

vec4 photonSphere() {
    // EN: Light orbiting at 1.5 Schwarzschild radii; seen edge-on it piles up into a thin rim (inverted Fresnel).
    // PT: Luz orbitando a 1,5 raios de Schwarzschild; vista de lado ela se acumula numa borda fina (Fresnel invertido).
    // ZH: 光在 1.5 倍史瓦西半径处绕行；侧视时堆积成细亮边（反菲涅耳）。
    float rim = pow(max(1.0 - facing(), 0.0), 5.0);
    float flick = 0.85 + 0.15 * snoise(objPos * 3.0 + vec3(Time * 0.4));
    return vec4(mix(ColorA.rgb, ColorB.rgb, rim) * rim * 2.2 * flick * Params.x, 1.0);
}

vec4 halo() {
    // EN: The far side of the disk, bent over the top and under the bottom of the shadow, plus the photon ring.
    // Params = (brightness, inner radius share); Params2 = (disk normal on screen x, y, face-on share).
    // PT: O lado de trás do disco, dobrado por cima e por baixo da sombra, mais o anel de fótons.
    // ZH: 吸积盘背面被弯折到阴影上方和下方，外加光子环。
    vec2 p = objPos.xy;
    float r = length(p);
    if (r > 1.0 || r < Params.y) discard;
    float d = (r - Params.y) / max(1.0 - Params.y, 1e-3);
    vec2 dir = p / max(r, 1e-4);
    float w = length(Params2.xy) > 1e-3 ? pow(abs(dot(dir, normalize(Params2.xy))), 1.6) : 1.0;
    w = mix(w, 1.0, Params2.z);
    float ang = atan(p.y, p.x);
    float n = 0.6 + 0.4 * snoise(vec3(cos(ang) * 3.0, sin(ang) * 3.0, d * 4.0 - Time * 0.8));
    float ring = exp(-d * 38.0) * 1.6;
    float arc = exp(-d * 5.0) * w * n * 1.3;
    vec3 col = diskColour(clamp(d * 0.9, 0.0, 1.0), mix(ColorA.rgb, ColorB.rgb, 0.45));
    return vec4((col * arc + vec3(1.0, 0.95, 0.9) * ring) * smoothstep(1.0, 0.75, d) * Params.x, 1.0);
}

vec4 stream() {
    // EN: Matter drawn into a hole: along the tube (0 nozzle, 1 horizon) the pattern scrolls ever faster,
    // V' = V - t (1 + 15 V^3), stretching the containment grid; it runs white-hot at the end. Params = (brightness,
    // grid cells around, speed, reverse: 1 flows from the far end, as plasma lifted off a star).
    // PT: Matéria puxada para um buraco: ao longo do tubo (0 bocal, 1 horizonte) o padrão corre cada vez mais rápido,
    // V' = V - t (1 + 15 V^3), esticando a grade de contenção; no fim fica branca de quente.
    // ZH: 被吸入黑洞的物质：沿管道（0 为喷口，1 为视界）图案越来越快地滚动，V' = V - t (1 + 15 V^3)，拉伸约束网格；末端白炽。
    float t = Params.w > 0.5 ? 1.0 - uv.y : uv.y;
    float flow = Params.w > 0.5 ? -1.0 : 1.0;
    float vs = t - flow * Time * Params.z * (1.0 + t * t * t * 15.0);
    vec4 hx = hexCell(vec2(uv.x * Params.y, vs * Params.y * 4.0));
    float line = smoothstep(0.40, 0.49, hexEdge(hx.xy));
    float plasma = 0.6 + 0.5 * sfbm(vec3(uv.x * 8.0, vs * 12.0, t * 3.0));
    float mu = facingD();
    vec3 col = mix(mix(ColorA.rgb, ColorB.rgb, t), vec3(1.0), pow(max(t, 0.0), 3.0));
    float a = (pow(max(mu, 0.0), 1.5) * plasma + line * 0.8 * (1.0 - 0.5 * t)) * smoothstep(0.0, 0.05, uv.y)
              * smoothstep(1.0, 0.97, uv.y);
    return vec4(col * a * Params.x, 1.0);
}

vec3 neutronCrust() {
    // EN: A neutron star's crust is a lattice of nuclei under 10^11 T: it cracks into plates; the cracks glow.
    // Params = (brightness, plates per radius); ColorA crack colour (electric cyan).
    // PT: A crosta de uma estrela de nêutrons é uma rede de núcleos sob 10^11 T: ela racha em placas; as rachaduras
    // brilham.
    // ZH: 中子星外壳是 10^11 T 磁场下的原子核晶格：它碎裂成板块，裂缝发光。
    vec3 n = normalize(objPos);
    vec2 w = worley(n * Params.y, Time * 0.2);
    float crack = 1.0 - smoothstep(0.0, 0.07, w.y - w.x);
    float plate = 0.75 + 0.25 * hash(floor(n * Params.y * 2.0));
    float mu = facing();
    vec3 col = mix(vec3(0.85, 0.95, 1.0) * plate, ColorA.rgb * 1.6, crack);
    col += ColorA.rgb * pow(max(1.0 - mu, 0.0), 2.0) * 0.8;
    return col * Params.x;
}

vec4 arc() {
    // Dipole field line: pulses run from pole to pole. Params = (brightness, pulses along, speed).
    float t = uv.y;
    float pulse = pow(max(0.5 + 0.5 * sin((t * Params.y - Time * Params.z) * 6.2831853), 0.0), 4.0);
    float mu = facingD();
    float core = pow(max(mu, 0.0), 2.0);
    vec3 col = mix(ColorA.rgb, vec3(1.0), core * 0.6 + pulse * 0.4);
    float a = (core * 0.9 + pulse * 0.8 * mu) * smoothstep(0.0, 0.04, t) * smoothstep(1.0, 0.96, t);
    return vec4(col * a * Params.x, 1.0);
}

float gridLine(float x, float px) {
    // Antialiased line at whole values of x, about px pixels wide whatever the distance.
    float d = abs(fract(x - 0.5) - 0.5) / max(fwidth(x), 1e-4);
    return 1.0 - smoothstep(0.5 * px, 0.5 * px + 1.0, d);
}

vec4 well() {
    // EN: Space-time grid sinking into the hole's well (D-527). Params = (brightness, lines across, depth colour
    // scale). A square grid drawn on the curved sheet, so straight lines visibly bend as they dive into the well;
    // near the throat the grid twists (frame dragging) and waves run outward. Lines stay a pixel or two wide at any
    // distance, so the grid no longer shimmers.
    // PT: Grade do espaço-tempo afundando no poço do buraco (D-527). Params = (brilho, linhas, escala de cor da
    // profundidade). Grade quadrada desenhada sobre a folha curva, então linhas retas se dobram ao mergulhar no
    // poço; perto da garganta a grade torce (arrasto de referencial) e ondas correm para fora. As linhas ficam com um
    // ou dois pixels a qualquer distância, então a grade não cintila mais.
    // ZH: 下沉至黑洞引力井的时空网格（D-527）。Params =（亮度、线数、深度颜色比例）。在弯曲的面上绘制方格，使直线在落入引力井时明显弯曲；
    // 喉部附近网格扭转（参考系拖曳），波向外传播。线宽在任意距离下都保持一到两个像素，网格不再闪烁。
    vec2 p = uv * 2.0 - 1.0;
    float r = length(p);
    if (r > 1.0) discard;
    float twist = (0.9 + 0.25 * sin(Time * 0.3)) * exp(-r * 9.0);
    float c = cos(twist), sn = sin(twist);
    vec2 q = mat2(c, sn, -sn, c) * p;
    float lines = max(Params.y, 20.0) * 0.5;
    float grid = max(gridLine(q.x * lines, 1.3), gridLine(q.y * lines, 1.3));
    float wave = 0.5 + 0.5 * sin(r * 26.0 - Time * 1.6);
    float depth = clamp(-objPos.y * Params.z, 0.0, 1.0);
    float a = grid * (0.75 + 0.6 * wave * wave) * smoothstep(1.0, 0.72, r) * smoothstep(0.03, 0.1, r)
        * (0.9 + 1.6 * depth);
    vec3 col = mix(ColorB.rgb, ColorA.rgb, depth) + vec3(1.0, 0.9, 0.75) * pow(depth, 4.0) * 0.6;
    return vec4(col * a * Params.x, 1.0);
}

vec4 glow() {
    // Billboard: objPos.xy in -1..1. Params = (brightness, inner radius, falloff, streamers);
    // Params2 = (disc bloom, photon ring radius, ring width, seed).
    vec2 p = objPos.xy;
    float r = length(p);
    if (r > 1.0) discard;
    float rs = Shape.z > 0.0 ? fade : Params.y;
    if (r < rs && Params2.x <= 0.0) discard;
    float d = max(r - rs, 0.0) / max(1.0 - rs, 1e-3);
    // Over the star's own disc only the faint disc bloom shows: the photosphere carries its own detail.
    float g = r < rs ? 0.0 : exp(-d * Params.z) * smoothstep(1.0, 0.8, r);
    float ang = atan(p.y, p.x);
    float st = fbm(vec3(cos(ang) * 3.0 + Params2.w, sin(ang) * 3.0, d * 1.2 - Time * 0.04));
    float rays = pow(abs(sin(ang * 5.0 + st * 4.0)), 6.0) * 0.5;
    g *= mix(1.0, 0.35 + 1.3 * st + rays, Params.w);
    float disc = r < rs ? Params2.x * (1.0 - 0.5 * r / max(rs, 1e-3)) : 0.0;
    float ring = Params2.y > 0.0 ? exp(-sq((r - Params2.y) / max(Params2.z, 1e-3))) : 0.0;
    vec3 col = mix(ColorA.rgb, ColorB.rgb, clamp(d, 0.0, 1.0)) * g + ColorA.rgb * disc + ColorB.rgb * ring * 1.5;
    return vec4(col * Params.x, 1.0);
}

vec4 particle() {
    float r = length(objPos.xy);
    if (r > 1.0) discard;
    float a = pow(max(1.0 - r, 0.0), 2.0) * fade;
    vec3 col = mix(ColorA.rgb, ColorB.rgb, uv.x) + vec3(1.0) * pow(max(1.0 - r, 0.0), 6.0) * 0.5;
    return vec4(col * a * Params.x, 1.0);
}

vec3 planet() {
    // Params = (brightness, band count, storm strength, seed); Params2.xyz = light direction (object space).
    vec3 n = normalize(objPos);
    float lat = n.y;
    float warp = fbm(n * 4.0 + vec3(Params.w, Time * 0.01, 0.0));
    float bands = 0.5 + 0.5 * sin(lat * Params.y + warp * 3.0);
    float storm = smoothstep(0.75, 0.9, noise(n * 3.0 + vec3(Params.w * 3.1))) * Params.z;
    vec3 col = mix(ColorB.rgb, ColorA.rgb, bands) * (0.8 + 0.4 * warp);
    col = mix(col, vec3(0.9, 0.55, 0.4), storm);
    float light = max(dot(n, normalize(Params2.xyz)), 0.0);
    float rim = pow(max(1.0 - facing(), 0.0), 3.0);
    return col * (0.08 + 0.95 * light) * Params.x + ColorA.rgb * rim * 0.25;
}

vec4 pixelPlanet() {
    // Params = (pixelRes, style, brightness, seed); Params2.xyz = light dir in quad space; Shape.rgb = accent.
    float res = max(8.0, Params.x);
    vec2 q = (floor(objPos.xy * res) + 0.5) / res;
    float r2 = dot(q, q);
    if (r2 > 1.0) discard;
    vec3 n = vec3(q.x, q.y, sqrt(max(0.0, 1.0 - r2)));
    float seed = Params.w;
    int style = int(Params.y + 0.5);
    vec3 col;
    if (style == 0) {
        float warp = fbm(vec3(n.x * 2.5, n.y * 4.0, seed));
        float bands = 0.5 + 0.5 * sin(n.y * 14.0 + warp * 2.8);
        col = mix(ColorB.rgb, ColorA.rgb, smoothstep(0.25, 0.75, bands));
        float spot = step(0.84, noise(n * 4.5 + vec3(seed * 2.1)));
        col = mix(col, Shape.rgb, spot * 0.85);
    } else if (style == 1) {
        float cont = fbm(n * 2.8 + vec3(seed * 1.7));
        col = mix(ColorB.rgb, ColorA.rgb, smoothstep(0.38, 0.65, cont));
        float polar = smoothstep(0.76, 0.88, abs(n.y) + cont * 0.12);
        col = mix(col, Shape.rgb, polar);
    } else if (style == 2) {
        vec2 w = worley(n * 4.2 + vec3(seed), 0.0);
        float crater = smoothstep(0.18, 0.42, w.x);
        col = mix(ColorB.rgb, ColorA.rgb, crater);
    } else {
        vec2 w = worley(n * 3.5 + vec3(seed * 1.3), 0.0);
        float crack = 1.0 - smoothstep(0.0, 0.10, w.y - w.x);
        col = mix(ColorB.rgb, ColorA.rgb, 0.4 + 0.6 * noise(n * 3.0 + vec3(seed)));
        col = mix(col, Shape.rgb, crack * 0.7);
    }
    float ndotl = dot(n, normalize(Params2.xyz));
    float light = 0.14 + 0.92 * smoothstep(-0.15, 0.65, ndotl);
    float rim = pow(max(1.0 - n.z, 0.0), 2.5) * max(0.0, ndotl + 0.25) * 0.35;
    return vec4((col * light + ColorA.rgb * rim) * Params.z, 1.0);
}

vec4 pixelRing() {
    // Params = (pixelRes, innerR, outerR, brightness)
    float res = max(12.0, Params.x);
    vec2 q = (floor(objPos.xy * res) + 0.5) / res;
    float r = length(q);
    if (r < Params.y || r > Params.z) discard;
    float t = (r - Params.y) / max(1e-3, Params.z - Params.y);
    float band = 0.5 + 0.5 * sin(t * 22.0);
    vec3 col = mix(ColorB.rgb, ColorA.rgb, band);
    float a = (0.55 + 0.35 * band) * smoothstep(0.0, 0.12, t) * smoothstep(1.0, 0.85, t);
    return vec4(col * a * Params.w, 1.0);
}

vec4 milkyWay() {
    // Params = (brightness, bandWidth, dustScale, seed)
    vec3 n = normalize(objPos);
    float band = exp(-sq(n.y / max(0.05, Params.y)));
    if (band < 0.01) discard;
    float wisp = 0.55 + 0.55 * fbm(n * Params.z + vec3(Params.w));
    float rift = 1.0 - 0.45 * smoothstep(0.45, 0.85, fbm(n * (Params.z * 2.1) + vec3(Params.w + 3.7)));
    vec3 col = mix(ColorB.rgb, ColorA.rgb, clamp(wisp * band, 0.0, 1.0));
    return vec4(col * band * wisp * rift * Params.x, 1.0);
}

void main() {
    int mode = int(Mode + 0.5);
    if (mode == 0) fragColor = vec4(star(), 1.0);
    else if (mode == 2) fragColor = prominence();
    else if (mode == 3) fragColor = jet();
    else if (mode == 4) fragColor = field();
    else if (mode == 5) fragColor = disk();
    else if (mode == 6) fragColor = vec4(0.0, 0.0, 0.0, 1.0);
    else if (mode == 7) fragColor = glow();
    else if (mode == 8) fragColor = particle();
    else if (mode == 9) fragColor = beam();
    else if (mode == 10) fragColor = vec4(planet(), 1.0);
    else if (mode == 11) fragColor = photonSphere();
    else if (mode == 12) fragColor = halo();
    else if (mode == 13) fragColor = stream();
    else if (mode == 14) fragColor = vec4(neutronCrust(), 1.0);
    else if (mode == 15) fragColor = arc();
    else if (mode == 16) fragColor = well();
    else if (mode == 17) fragColor = particle();
    else if (mode == 18) fragColor = pixelPlanet();
    else if (mode == 19) fragColor = pixelRing();
    else if (mode == 20) fragColor = milkyWay();
    else if (mode == 21) fragColor = vec4(star2(), 1.0);
    else if (mode == 23 || mode == 25) fragColor = surfaceFire();
    else if (mode == 24) fragColor = flare();
    else fragColor = vec4(ColorA.rgb, 1.0);
    // EN: NaN or Inf from any pass would spread over the whole frame with additive blending on some drivers
    // (NVIDIA): a black screen near the megastructure. Drop such pixels and never add negative light.
    // PT: NaN ou Inf de qualquer passada se espalha pelo quadro inteiro com blend aditivo em alguns drivers
    // (NVIDIA): tela preta perto da megaestrutura. Descarta esses pixels e nunca soma luz negativa.
    // ZH: 任何通道产生的 NaN 或 Inf 在部分驱动（NVIDIA）的加性混合下会扩散到整帧：巨构附近黑屏。丢弃这些像素，且绝不叠加负光。
    if (any(isnan(fragColor)) || any(isinf(fragColor))) discard;
    fragColor = clamp(fragColor, vec4(0.0), vec4(64.0));
    fragColor.rgb *= Gain;
}
