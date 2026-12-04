---
navigation:
  title: Matrioshka Brain
  icon: typeomega:matrioshka_brain
---

# Matrioshka Brain

The **Matrioshka Brain** wraps the Nexus star in nested shells of computers, one per phase. It operates only in the **Nexus System**.

<MultiblockScene machine="typeomega:matrioshka_brain" />

## Shell Computing & Temperature

Each shell $n$ computes according to Landauer's limit:

<Latex expr="\text{CWU/t}_n \propto \frac{2^{21+n} \cdot \text{clock}}{T}" />

Shell temperature depends on its radius $r$ and the clock multiplier:

<Latex expr="T \propto \frac{\text{clock}^{1/4}}{\sqrt{r}}" />

Colder outer shells compute the most.

## Clock, Cooling & Thermal Inertia

- **Clock**: Adjustable in steps up to the maximum clock.
- **Coolant**: The best coolant in the hatches (**Liquid Helium**, **Superfluid Helium**, or **Dimensionally Shifted Superfluid**) pulls the shell temperature $T$ toward the coolant's temperature $T_c$:

<Latex expr="T' = T_c + (T - T_c) \cdot (1 - \eta \cdot \text{supply})" />

- **Thermal Inertia**: Temperatures close part of the gap each second, allowing short clock peaks to be held.
- **Overheat & Fracture**: Above the temperature limit (raised by Phase 4), a shell stops computing and loses integrity each second (halved with Phase 5). At **0 %** integrity, the shell fractures and stays off until repaired with its own shell blocks.
- **Interarm Void**: Past the interarm void (via the **Stellar Engine**), the shells run colder.

## Output & $\Psi$ Generation

- Sends CWU through **Optical Data Transmission Hatches**.
- Unused CWU becomes $\Psi$:

<Latex expr="\Psi/\text{s} \propto (\text{max CWU/t} \times 20 - \text{CWU used})" />
