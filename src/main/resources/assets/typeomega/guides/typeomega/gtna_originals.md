---
navigation:
  title: GTNA Signature Multiblocks
  icon: gtna:kinetic_orbital_lance
---

# GTNA Signature Multiblocks

These four original GTNA multiblocks reward engineering calculations and physical intuition.

## Kinetic Orbital Lance (`gtna:kinetic_orbital_lance`, UEV)
Fires mass-driver projectiles at moons and asteroids. Survey progress saturates exponentially with recovered mass:

<Latex expr="\text{survey}(B) = 1 - e^{-m_{\text{recovered}} / m_0}" />

Manage barrel temperature (misfire at **2,500 K**), liner wear, and bench mass/heat budgets to unlock deeper targets like **Psyche**, **Europa**, and **Nexus-1**.

<MultiblockScene machine="gtna:kinetic_orbital_lance" />

## Antimatter Collider Ring (`gtna:antimatter_collider_ring`, UIV)
A circular particle accelerator governed by magnetic rigidity and beam luminosity:

<Latex expr="p = 0.3 \, B \, \rho, \qquad \mathcal{L} = \frac{f_{\text{rev}} \, n_b \, N^2}{4 \pi \sigma^2}" />

Discover Standard Model particles at **5σ** statistical significance while keeping liquid helium cryo-cooling above quench thresholds. Electron mode (`e+e-`) hits the **100 GeV** synchrotron radiation wall ($E^4$).

<MultiblockScene machine="gtna:antimatter_collider_ring" />

## Dimensional Rift Gate (`gtna:dimensional_rift_gate`)
Stabilizes dimensional harmonics across biome-linked rifts while tracking seismic strain.

<MultiblockScene machine="gtna:dimensional_rift_gate" />
