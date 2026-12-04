---
navigation:
  title: Fusion Suppressor
  icon: typeomega:fusion_suppressor
---

# Fusion Suppressor

The **Fusion Suppressor** damps the fusion of its system's star and reads its neutrinos for astrophysics research.

<MultiblockScene machine="typeomega:fusion_suppressor" />

## Suppression, Field & Research

- **Suppression ($S$)**: Adjustable from **0 %** to **100 %** in steps of **10 %**.
- **Research (Phase 2+)**:

<Latex expr="\text{Research/s} = 4 \cdot S \cdot \sqrt{\frac{L}{L_\odot}}" />

- **Field Power & Cooling**: The suppression field draws up to $2^{36}\;\text{EU/t} \cdot S \cdot \sqrt{L/L_\odot}$, cooling the star's surface to:

<Latex expr="T_{\text{surface}} = T \cdot (1 - 0.3\,S)" />

## Core Pressure Deficit & Collapse

- **Deficit**: Builds at $+(S - 50\%)/2$ per mille per second above **50 %** suppression, and recovers at **-5** per mille per second below **50 %**.
- **Full Deficit (1,000‰)**: Once the probes (Phase 4) are built, a star of **8 $M_\odot$** or more is ready to collapse:
  - **Supernova**: Produces $64 \cdot M \cdot Z$ dust of each r-process element (a tenth without Phase 5), leaves a **1.4 $M_\odot$** neutron star, and grants **2,000** research.
  - **Black Hole**: **60 %** of the star remains as a black hole, granting **5,000** research.
- **Helium Flash**: A lighter star only flares, costing the suppressor rings **250** integrity (out of **1,000**) and half the deficit. Repair with suppressor ring blocks.

> [!WARNING]
> A collapsed star does not come back: perform this only in a disposable system.
