---
navigation:
  title: Endgame Classics (BEC, EoH, Godforge)
  icon: gtna:eye_of_harmony
---

# Endgame Classics (BEC, Eye of Harmony, Forge of the Gods)

## Bose-Einstein Condensate (BEC) Line (UIV)
A distributed topology rather than a single all-in-one box:
1. **Entanglement Apparatus** converts fluids into entangled condensates.
2. **Containment Field** buffers condensate storage.
3. **Maxwell Gate** acts as a directional diode/storage bus.
4. **Observation Array** routes power, nanites, and condensate to **IO Nodes** and **BEC Assemblers**.

## Eye of Harmony (`gtna:eye_of_harmony`)
Simulates miniature planetary systems using bulk **Hydrogen** and **Helium** (`1B mB × (tier + 1)` — **no Stocking Hatches**). Trade off **Time Dilation** (`0.5×` time, `-9.25%` chance per tier) against **Stabilisation** (`+5%` chance, `-5%` yield, `-5%` EU return per tier).

<MultiblockScene machine="gtna:eye_of_harmony" />

## Forge of the Gods (`gtna:forge_of_gods`)
Modular star-forging with ring voltage scaling and logarithmic fuel-factor heat:

<Latex expr="V_{\max} = V_{\text{base}} \cdot 4^{\text{rings}}, \qquad \text{Heat} = \log_{1.5}(f) \cdot 1000 + 12601" />

<MultiblockScene machine="gtna:forge_of_gods" />
