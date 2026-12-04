---
navigation:
  title: Star Lifter
  icon: typeomega:star_lifter
---

# Star Lifter

The **Star Lifter** extracts matter directly from the system's star via Criswell star lifting, sorting the captured plasma into elements.

<MultiblockScene machine="typeomega:star_lifter" />

## Lifting Physics

Each kilogram of lifted matter must climb out of the star's gravitational well at **50 %** lift efficiency (e☉ ≈ 1.907 × 10¹¹ J/kg for the Sun):

<Latex expr="e = \frac{G M}{R}" />

As the star loses mass (10⁶ years of lifting per second of play), its luminosity and lifetime scale along the main sequence:

<Latex expr="L \propto M^4, \quad t \propto \frac{M}{L}" />

A lighter star becomes dimmer, cooler, and longer-lived.

## Operating Modes & Capture

- **Thermal (Phase 1)**: Heater petals drive a thermal wind up to 10¹¹ kg/s.
- **Ring (Phase 2)**: The equatorial ring current funnels plasma out of the poles up to 10¹² kg/s.
- **Deep (Phase 5)**: Stirring arcs bring core helium and metals to the surface and mix fresh fuel down; running above **60 %** rate builds instability.
- **Polar Chalices**: Capture **85 %** of lifted matter (compared to **15 %** without them).
