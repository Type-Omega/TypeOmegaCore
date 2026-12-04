---
navigation:
  title: Stellar Hoop
  icon: typeomega:stellar_hoop
---

# Stellar Hoop

The **Stellar Hoop** is a ring that turns through the corona of any system's star, running **Fusion Reactor**, **Electric Blast Furnace**, and **Plasma Forge** recipes using the corona's heat.

<MultiblockScene machine="typeomega:stellar_hoop" />

## Corona Heat & Speed

The star supplies the heat while the network only powers the magnets:
- **Speed**: Runs **2×** as fast as standard machines.
- **EU Cost**: Pays **50 %** of the normal EU cost.
- **Dive Height ($h$)**: Adjustable from **2 %** to **30 %** of $R_\odot$, in steps of **2 %**.
- **Corona Temperature**:

<Latex expr="T(h) = T_{\text{base}} + \Delta T \cdot \left(1 - e^{-h/4\%}\right)" />

Recipes up to the current corona temperature can run.

## Parallelism & Phases

Parallelism scales with dive height and phase:

<Latex expr="P = P_0 \cdot e^{-(h - 2\%)/10\%}" />

| Phase | Base Parallel ($P_0$) |
| --- | --- |
| Phase 1 | 16 |
| Phase 2 | 256 |
| Phase 3 | 512 |
| Phase 4 | 512 (radiators cut shield load by **60 %**) |
| Phase 5 | 1,024 (second hoop runs higher and doubles the crucibles) |

## Shield Load & Cooling

<Latex expr="Q = 100 \cdot e^{-(h - 2\%)/5\%} \cdot \frac{P}{256}" />

The best coolant in the hatches is consumed first:
- **Liquid Helium**: **1** load unit per mB
- **Helium II (Superfluid)**: **3** load units per mB
- **Dimensionally Shifted Superfluid**: **10** load units per mB

Uncooled load wears the shields by up to **20** integrity per second (out of **1,000**). At **0 %** integrity, the hoop stops until repaired with shield and hull blocks.
