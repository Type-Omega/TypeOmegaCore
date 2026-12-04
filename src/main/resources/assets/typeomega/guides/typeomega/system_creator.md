---
navigation:
  title: Interstellar System Creator
  icon: typeomega:system_creator
---

# Interstellar System Creator

The **Interstellar System Creator** gathers a hydrogen cloud, collapses it, and ignites a new star in its own star system.

<MultiblockScene machine="typeomega:system_creator" />

## Gathering, Cost & Collapse

- **Hydrogen Cloud**: Requires $M \times 1{,}000{,}000\;\text{mB}$ of hydrogen (hydrogen plasma counts **10×**), gathered at up to **50,000 mB/s**.
- **Cost**: Costs $\Psi = 2^{20} \cdot M \cdot Z$ and $16 \cdot M \cdot Z$ iron dust.
- **Collapse**: Collapses in its free-fall time, from **20 s** to **300 s**. Dispersing a cloud loses what was gathered and the $\Psi$ spent.

## Ignition & Star Kinds

- **Fusion Candle (Phase 3)**: Pays $E \propto M^2 / R$ (at $2^{41}\;\text{EU}$ base) over **20 s**; without it, only a **Red Dwarf** ignites.
- **Star Kinds**: Can create a **Red Dwarf**, **Yellow Dwarf**, **White Star**, **Blue Giant**, **Neutron Star**, or **Black Hole**.
- **Remnants**: Remnants are computed through the lens at **4×** the $\Psi$.
- **Metallicity ($Z$)**: Ranges from **0.5×** to **3×** the Sun, setting how rich the system is.

## Systems & Dimensional Era

Each star becomes its own system, accessible from the controller's landing platform. Creating systems advances the **Dimensional Era**:
- **Type I**: **1** system
- **Type II**: **3** systems
- **Type III**: **6** systems
