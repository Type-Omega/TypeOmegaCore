---
navigation:
  title: Solar System Disintegrator
  icon: typeomega:disintegrator
---

# Solar System Disintegrator

The **Solar System Disintegrator** dismantles a created star system layer by layer by paying its gravitational binding energy.

<MultiblockScene machine="typeomega:disintegrator" />

## Binding Energy

<Latex expr="U = 2^{52}\;\text{EU} \cdot \left(\frac{M}{M_\odot}\right)^2" />

Paid from the Nexus network at $2^{36}\;\text{EU/t}$ per phase. Taking a share $f$ of the mass costs:

<Latex expr="e = 1 - (1 - f)^{5/3}" />

of $U$.

## Layers & Yields

- **Crust (to 25 %)**, **Mantle (to 60 %)**, **Core (to 90 %)**: Each element yields $4{,}096 \times \%\;\text{taken} \times (M/M_\odot) \times Z$ dust.
- **Star (last 10 %)**: Yields **1,000,000 mB** of gas per % per $M_\odot$ (three parts hydrogen to one part helium).

## Stopping & System Wipe

You can choose where to stop: stopping before the star keeps the system intact. Taking the star erases the system, and its terrain is wiped at the next server start.
