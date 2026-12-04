---
navigation:
  title: Black Hole Suprashell
  icon: typeomega:suprashell
---

# Black Hole Suprashell

The **Black Hole Suprashell** is a static shell world held around a system's black hole. It operates only where the centre of the system is a black hole.

<MultiblockScene machine="typeomega:suprashell" />

## Modules & Room

- **Modules**: GTCEu multiblock controllers placed in its input buses act as modules, running all of their recipe types with **64** parallels each.
- **Room**: Available room scales as $r^2$ modules ($r$ in Schwarzschild radii $r_s$), capped at **64** modules per built phase.

## Radius & Gravitational Time Dilation

Shell radius $r$ is adjustable from **1.5** to **20** $r_s$ in steps of **0.5** $r_s$. Clocks run at:

<Latex expr="\tau = \sqrt{1 - \frac{r_s}{r}}" />

Lowering matter pays $1 - \tau$ of its rest energy, so:

<Latex expr="\text{EU per recipe} = \text{base} \cdot \tau" />

- **Close**: Cheap and slow, with room for few modules.
- **Far**: Full EU price, fast clocks, and room for hundreds of modules.
