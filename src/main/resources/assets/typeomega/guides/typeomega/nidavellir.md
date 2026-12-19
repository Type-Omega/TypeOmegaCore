---
navigation:
  title: Nidavellir Hyperforge
  icon: typeomega:nidavellir
---

# Nidavellir Hyperforge

The **Nidavellir Hyperforge** presses alloys under neutronium around a neutron star, pulsar, or magnetar. The four-phase Régia refit builds the controls and hatch ports into the static front face. It runs **Alloy Blast Smelter** and **Ultimate Material Forge** recipes in huge batches.

<MultiblockScene machine="typeomega:nidavellir" />

## Compression & Neutronium

Compression c starts at **0** and gains one step per phase after Phase 1. The Régia refit tops out at **3**:

<Latex expr="\text{Parallel} = P_0 \cdot 2^c \quad \text{for } 2^c \text{ neutronium dust per batch}" />

Without enough neutronium dust for one batch, the forge waits. EU comes from the Nexus network as in the base recipe.

## Stellar Bonuses

- **Neutron Star**: Its magnetosphere presses **4×** as fast.
- **Pulsar Vicinity**: Once past the pulsar vicinity (via the **Stellar Engine**), neutronium cost is halved (minimum **1**).
