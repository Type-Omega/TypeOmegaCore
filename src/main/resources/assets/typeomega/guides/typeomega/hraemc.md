---
navigation:
  title: HRAE-MC
  icon: typeomega:hraemc
---

# HRAE-MC

The **HRAE-MC** is a black hole power plant that operates only in systems where the star has collapsed or was created as a black hole.

<MultiblockScene machine="typeomega:hraemc" />

## Accretion & Feeding

- **Feeding**: One unit is any item or **1,000 mB** of any fluid. Feeding adds to the black hole's mass (raising its Eddington limit) and spins it up by $2 \times 10^{-5}$ per unit at $1\;M_\odot$.
- **Accretion Energy**: Each unit yields $2^{32}\;\text{EU} \cdot \eta$, where efficiency $\eta$ scales with spin $a$ (up to $a = 0.998$).
- **Eddington Limit**: Accretion power is capped at:

<Latex expr="P_{\text{Edd}} = 2^{40}\;\text{EU/t} \cdot \frac{M}{M_\odot}" />

## Penrose Process, Jets & Research

- **Penrose Process**: Extracts $2^{38}\;\text{EU/t} \cdot (M/M_\odot) \cdot \text{share} \cdot a$ (adjustable in **10 %** steps), spinning the black hole down.
- **Polar Collars (Phase 4)**: Capture the Blandford-Znajek jets:

<Latex expr="P_{\text{jets}} = P_{\text{accretion}} \cdot a^2" />

- **Antennas (Phase 5)**: Generate $\log_2(\text{power}) / 4$ astrophysics research per second. All generated EU goes to the Nexus network.
