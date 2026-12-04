---
navigation:
  title: Stellar Harvester
  icon: typeomega:stellar_harvester
---

# Stellar Harvester

The **Stellar Harvester** heats the core of its system's star until it burns its entire lifetime in hours, sending the resulting power directly to the **Nexus network**.

<MultiblockScene machine="typeomega:stellar_harvester" />

## Core Heating & Burn Boost

Core heating $h$ can be raised per phase in steps. The burn rate scales as:

<Latex expr="\text{boost} = (1 + h)^n" />

- **$n$**: Proton-proton chain exponent for stars up to **1.3** $M_\odot$, and CNO cycle exponent above **1.3** $M_\odot$.

## Power & Energy Budget

- **Power Output**: Scales with stellar luminosity $L/L_\odot$ and the burn boost, starting from $2^{30}\;\text{EU/t}$ at solar luminosity.
- **Total Budget**:

<Latex expr="E_{\text{budget}} = 2^{60}\;\text{EU} \cdot \frac{M}{M_\odot} \cdot \text{fuel left}" />

Heating harder burns the star faster, never yielding more total energy.

## Stellar Remnants

When the core is spent, the star collapses according to its mass (this cannot be undone—use a disposable system):
- **Below 8 $M_\odot$**: White Dwarf
- **8 to 20 $M_\odot$**: Neutron Star (feeds the **Nidavellir Hyperforge**)
- **Above 20 $M_\odot$**: Black Hole (feeds the **HRAE-MC**)
