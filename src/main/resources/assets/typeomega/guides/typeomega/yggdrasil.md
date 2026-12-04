---
navigation:
  title: Yggdrasil Orchid
  icon: typeomega:yggdrasil
---

# Yggdrasil Orchid

The **Yggdrasil Orchid** is a gas giant seeded with floating gardens inside a shell of hexagonal glass, running **Greenhouse** recipes from seeds in the input bus.

<MultiblockScene machine="typeomega:yggdrasil" />

## Parallelism & Biomass

- **256** parallels per built phase.
- Every harvest also outputs **100 mB** of Biomass.
- EU comes from the Nexus network as in the base recipe.

## Garden Depth & Growth

Garden depth $z$ is adjustable from **0** to **8** scale heights in steps of **0.5**. Light attenuates downward while carbon increases:

<Latex expr="I = L \cdot e^{-z}, \quad c = 0.05 \cdot e^{z}" />

<Latex expr="\text{growth} = \frac{I}{I + 0.3} \cdot \frac{c}{c + 1.0}" />

The harvest rate scales as $10 \times \text{growth}$. The optimal depth is:

<Latex expr="z^* = \frac{1}{2} \ln\!\left(\frac{L \cdot K_C}{c_0 \cdot K_I}\right)" />

which is deeper around brighter stars.
