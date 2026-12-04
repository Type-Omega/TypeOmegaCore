---
navigation:
  title: Extrator Estelar
  icon: typeomega:star_lifter
---

# Extrator Estelar

O **Extrator Estelar** (D-317) extrai matéria diretamente da estrela do sistema por meio de *star lifting* de Criswell, separando o plasma capturado em elementos.

<MultiblockScene machine="typeomega:star_lifter" />

## Física da Extração

Cada quilograma de matéria extraída precisa escapar do poço gravitacional da estrela com **50 %** de eficiência (<Latex expr="e_{\odot} \approx 1.907 \times 10^{11}\;\text{J/kg}" /> para o Sol):

<Latex expr="e = \frac{G M}{R}" />

Conforme a estrela perde massa (<Latex expr="10^{6}" /> anos de extração por segundo de jogo), sua luminosidade e tempo de vida variam na sequência principal:

<Latex expr="L \propto M^4, \quad t \propto \frac{M}{L}" />

Uma estrela mais leve torna-se menos luminosa, mais fria e vive por mais tempo.

## Modos de Operação e Captura

- **Térmico (Fase 1)**: Pétalas aquecedoras geram um vento térmico de até <Latex expr="10^{11}\;\text{kg/s}" />.
- **Anel (Fase 2)**: A corrente equatorial funila o plasma pelos polos em até <Latex expr="10^{12}\;\text{kg/s}" />.
- **Profundo (Fase 5)**: Arcos de agitação trazem hélio e metais do núcleo à superfície e misturam combustível novo; operar acima de **60 %** aumenta a instabilidade.
- **Cálices Polares**: Capturam **85 %** da matéria extraída (contra **15 %** sem eles).
