---
navigation:
  title: Clássicos de Endgame (BEC, EoH, Godforge)
  icon: gtna:eye_of_harmony
---

# Clássicos de Endgame (BEC, Eye of Harmony, Forge of the Gods)

## Linha Bose-Einstein Condensate — BEC (UIV)
Topologia distribuída em rede em vez de uma única máquina:
1. **Entanglement Apparatus** converte fluidos em condensado emaranhado.
2. **Containment Field** armazena o condensado.
3. **Maxwell Gate** atua como diodo/barramento direcional.
4. **Observation Array** distribui energia, nanites e condensado para os **IO Nodes** e **BEC Assemblers**.

## Eye of Harmony (`gtna:eye_of_harmony`)
Simula sistemas planetários em miniatura consumindo **Hidrogênio** e **Hélio** em massa (`1B mB × (tier + 1)` — **sem Stocking Hatches**). Equilibre **Dilatação Temporal** (`0,5×` tempo, `-9,25%` chance por tier) contra **Estabilização** (`+5%` chance, `-5%` yield, `-5%` retorno de EU por tier).

<MultiblockScene machine="gtna:eye_of_harmony" />

## Forge of the Gods (`gtna:forge_of_gods`)
Forja estelar modular com escala de voltagem por anéis e calor logarítmico por fator de combustível:

<Latex expr="V_{\max} = V_{\text{base}} \cdot 4^{\text{anéis}}, \qquad \text{Heat} = \log_{1.5}(f) \cdot 1000 + 12601" />

<MultiblockScene machine="gtna:forge_of_gods" />
