---
navigation:
  title: Câmara Estelar
  icon: typeomega:stellar_chamber
---

# Câmara Estelar

A **Câmara Estelar** (D-472 / D-473) contém a estrela da equipe e concede a ela um **orçamento de manipulação** por segundo baseado no tipo e na massa da estrela. Apenas uma Câmara Estelar ativa pode conter uma mesma estrela por vez.

<MultiblockScene machine="typeomega:stellar_chamber" />

## Orçamento de Manipulação

Cada tipo de estrela possui um orçamento nominal <Latex expr="B_{kind}" /> (unidades/s) em sua massa nominal <Latex expr="M_{kind}" />:

| Tipo de Estrela | Orçamento Nominal (unidades/s) |
| --- | --- |
| Anã Vermelha | 2 |
| Anã Branca | 3 |
| Anã Amarela | 4 |
| Estrela Branca | 6 |
| Estrela de Nêutrons | 8 |
| Gigante Azul | 10 |
| Buraco Negro | 12 |

O orçamento total cresce com a raiz quadrada da massa <Latex expr="M" /> da estrela:

<Latex expr="B = B_{kind} \cdot \sqrt{\frac{M}{M_{kind}}} \cdot m_{BVI}" />

onde <Latex expr="m_{BVI} = 2" /> após desbloquear **Barrow BVI-** (e <Latex expr="1" /> caso contrário).

## Divisão Proporcional e Penalidade sem Câmara

As megaestruturas ligadas declaram sua demanda <Latex expr="D" /> a cada segundo. Acima do orçamento, todas desaceleram na mesma proporção sem destruir a estrela:

<Latex expr="S = \min\!\left(1,\; \frac{B}{D}\right)" />

Sem uma Câmara Estelar (já que a Câmara exige **Barrow BV-** e megaestruturas do Tipo I usam uma estrela antes disso), as megaestruturas operam na estrela natal a **25 %** da saída.

## Marcos de Barrow

- **BV-**: Desbloqueia a contenção estelar (Câmara Estelar).
- **BVI-**: Dobra o orçamento de manipulação de todas as estrelas.
- **BΩ-**: Desbloqueia a mudança do tipo da estrela.
