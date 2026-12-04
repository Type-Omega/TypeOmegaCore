---
navigation:
  title: Orquídea Yggdrasil
  icon: typeomega:yggdrasil
---

# Orquídea Yggdrasil

A **Orquídea Yggdrasil** é um gigante gasoso semeado com jardins flutuantes dentro de uma casca de vidro hexagonal, executando receitas de **Estufa** com as sementes no barramento de entrada.

<MultiblockScene machine="typeomega:yggdrasil" />

## Paralelismo e Biomassa

- **256** paralelos por fase construída.
- Cada colheita também gera **100 mB** de Biomassa.
- O EU vem da rede Nexus como na receita base.

## Profundidade do Jardim e Crescimento

A profundidade $z$ do jardim é ajustável de **0** a **8** alturas de escala em passos de **0,5**. A luz atenua para baixo enquanto o carbono aumenta:

<Latex expr="I = L \cdot e^{-z}, \quad c = 0{,}05 \cdot e^{z}" />

<Latex expr="\text{crescimento} = \frac{I}{I + 0{,}3} \cdot \frac{c}{c + 1{,}0}" />

A taxa de colheita escala como $10 \times \text{crescimento}$. A profundidade ideal é:

<Latex expr="z^* = \frac{1}{2} \ln\!\left(\frac{L \cdot K_C}{c_0 \cdot K_I}\right)" />

sendo mais profunda ao redor de estrelas mais brilhantes.
