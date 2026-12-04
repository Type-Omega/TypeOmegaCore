---
navigation:
  title: Quasi-Stellar Obliterator
  icon: typeomega:qso
---

# Quasi-Stellar Obliterator

The **Quasi-Stellar Obliterator** is a system-sized gun built around its quasar, defining the **Final Era**.

<MultiblockScene machine="typeomega:qso" />

## Charging & Capacitor Leak

- **Charge Input (per second)**:

<Latex expr="\text{input} = 2^{40}\;\text{EU/t} \cdot \frac{M}{M_\odot} \cdot 20 + 2^{42}\;\text{EU} \cdot \text{draw}" />

where **draw** is adjustable from **0** to **16** from the Nexus network.
- **Capacitor Leak**: Leaks **1 %** per second, setting a charge ceiling at $\text{ceiling} = \text{input} / 0.01$.

## Shots & Negentropy

- **Shot Size ($k$)**: Sizes up to $2 + \text{phases}$ (at most **7**).
- **Tradeoff**: Larger shots waste less energy on aiming, but fill slowly and leak more; past the ceiling, a shot can never fire.
- **Finite World Negentropy**: The world's negentropy (**100,000** stock) is finite and shared by everyone. Once spent (with the world rule enabled), the next shot is the last—ending the game.
