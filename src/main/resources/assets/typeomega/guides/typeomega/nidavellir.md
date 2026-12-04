---
navigation:
  title: Nidavellir Hyperforge
  icon: typeomega:nidavellir
---

# Nidavellir Hyperforge

The **Nidavellir Hyperforge** is a disc of four concentric rings around a neutron star, pulsar, or magnetar that presses alloys under neutronium. It runs **Alloy Blast Smelter** and **Ultimate Material Forge** recipes in huge batches.

<MultiblockScene machine="typeomega:nidavellir" />

## Compression & Neutronium

Compression $c$ scales from **0** to **4** (one step per phase after Phase 1), granting:

<Latex expr="\text{Parallel} = P_0 \cdot 2^c \quad \text{for } 2^c \text{ neutronium dust per batch}" />

Without enough neutronium dust for one batch, the forge waits. EU comes from the Nexus network as in the base recipe.

## Stellar Bonuses

- **Neutron Star**: Its magnetosphere presses **4×** as fast.
- **Pulsar Vicinity**: Once past the pulsar vicinity (via the **Stellar Engine**), neutronium cost is halved (minimum **1**).
