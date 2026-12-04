---
navigation:
  title: Stellar Engine
  icon: typeomega:stellar_engine
---

# Stellar Engine

The **Stellar Engine** moves the entire **Nexus System** using a **Shkadov mirror** and a **Caplan engine** around its star. It operates only in the Nexus System.

<MultiblockScene machine="typeomega:stellar_engine" />

## Thrust Mechanics

- **Shkadov Mirror (Phase 2)**: Reflects starlight asymmetrically on one side:

<Latex expr="F_{\text{Shkadov}} = 0.25 \cdot \frac{L}{c}" />

- **Caplan Engine (Phase 4)**: Expels a thermonuclear jet with exhaust velocity $v_e = 0.01\,c$ and maximum mass flow $\dot{m} = 10^{12}\;\text{kg/s}$:

<Latex expr="F_{\text{Caplan}} = \beta \cdot \dot{m} \cdot v_e" />

- **Power & Plasma**: Its magnets draw $2^{36}\;\text{EU/t}$ from the Nexus network; when unpowered, only the Shkadov mirror pushes. At full power, it produces **1,000 mB/s** of hydrogen plasma and **250 mB/s** of helium plasma.

## $\Delta v$, Jet Share ($\beta$) & Tension

- **Velocity Gain**:

<Latex expr="\Delta v / \text{s} = \frac{F}{M} \times 10^6\;\text{years}" />

Gathered $\Delta v$ belongs to the owner and never decreases.
- **Main Jet Share ($\beta$)**: Adjustable from **50 %** to **90 %** in steps of **5 %**; the remainder pushes back into the star.
- **Tension**: Above **70 %**, the counter-jet cannot hold the star steady, causing the cage to lose up to **20** integrity per second (out of **1,000**) at full tension. Repair with rib and hoop blocks.

## Galactic Regions & Bonuses

Reaching new $\Delta v$ thresholds unlocks galactic regions and raises the Stellar era up to the galactic core:

- **Orion Edge**: Bonus lifted matter.
- **Interarm Void**: Matrioshka Brain shells run colder.
- **Emission Nebula**: Bonus hydrogen plasma.
- **Pulsar Vicinity**: Fresh neutronium.
