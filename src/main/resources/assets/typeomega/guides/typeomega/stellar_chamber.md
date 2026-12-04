---
navigation:
  title: Stellar Chamber
  icon: typeomega:stellar_chamber
---

# Stellar Chamber

The **Stellar Chamber** (D-472 / D-473) holds a team's star and grants it a per-second **manipulation budget** based on the star's kind and mass. Only one live Stellar Chamber can hold a given star at a time.

<MultiblockScene machine="typeomega:stellar_chamber" />

## Manipulation Budget

Each star kind has a nominal budget <Latex expr="B_{kind}" /> (units/s) at its nominal mass <Latex expr="M_{kind}" />:

| Star Kind | Nominal Budget (units/s) |
| --- | --- |
| Red Dwarf | 2 |
| White Dwarf | 3 |
| Yellow Dwarf | 4 |
| White Star | 6 |
| Neutron Star | 8 |
| Blue Giant | 10 |
| Black Hole | 12 |

The total budget grows with the square root of the star's mass <Latex expr="M" />:

<Latex expr="B = B_{kind} \cdot \sqrt{\frac{M}{M_{kind}}} \cdot m_{BVI}" />

where <Latex expr="m_{BVI} = 2" /> once **Barrow BVI-** is unlocked (and <Latex expr="1" /> otherwise).

## Proportional Share & No-Chamber Penalty

Linked megastructures declare their manipulation demand <Latex expr="D" /> each second. Above the budget, every linked megastructure slows down by the same proportional share without destroying the star:

<Latex expr="S = \min\!\left(1,\; \frac{B}{D}\right)" />

Without a Stellar Chamber (since the Chamber requires **Barrow BV-** while Type I megastructures can use a star earlier), linked megastructures operate on the home star at **25 %** output.

## Barrow Milestones

- **BV-**: Unlocks stellar containment (Stellar Chamber).
- **BVI-**: Doubles every star's manipulation budget.
- **BΩ-**: Unlocks changing the star's kind.
