---
navigation:
  title: Aro Estelar
  icon: typeomega:stellar_hoop
---

# Aro Estelar

O **Aro Estelar** é um anel que gira através da coroa da estrela de qualquer sistema, executando receitas de **Reator de Fusão**, **Alto-Forno Elétrico** e **Forja de Plasma** com o calor da coroa.

<MultiblockScene machine="typeomega:stellar_hoop" />

## Calor da Coroa e Velocidade

A estrela fornece o calor enquanto a rede alimenta apenas os ímãs:
- **Velocidade**: Opera **2×** mais rápido que máquinas padrão.
- **Custo de EU**: Consome **50 %** do EU normal.
- **Altura de Mergulho ($h$)**: Ajustável de **2 %** a **30 %** de $R_\odot$, em passos de **2 %**.
- **Temperatura da Coroa**:

<Latex expr="T(h) = T_{\text{base}} + \Delta T \cdot \left(1 - e^{-h/4\%}\right)" />

Receitas até a temperatura atual da coroa podem ser executadas.

## Paralelismo e Fases

O paralelismo escala com a altura de mergulho e a fase:

<Latex expr="P = P_0 \cdot e^{-(h - 2\%)/10\%}" />

| Fase | Paralelismo Base ($P_0$) |
| --- | --- |
| Fase 1 | 16 |
| Fase 2 | 256 |
| Fase 3 | 512 |
| Fase 4 | 512 (radiadores reduzem a carga nos escudos em **60 %**) |
| Fase 5 | 1.024 (segundo aro opera mais alto e dobra os cadinhos) |

## Carga nos Escudos e Resfriamento

<Latex expr="Q = 100 \cdot e^{-(h - 2\%)/5\%} \cdot \frac{P}{256}" />

O melhor refrigerante nas escotilhas é usado primeiro:
- **Hélio Líquido**: **1** unidade de carga por mB
- **Hélio II (Superfluido)**: **3** unidades de carga por mB
- **Superfluido Dimensionalmente Deslocado**: **10** unidades de carga por mB

Carga não resfriada desgasta os escudos em até **20** de integridade por segundo (de **1.000**). Com **0 %** de integridade, o aro para até ser reparado com blocos de escudo e casco.
