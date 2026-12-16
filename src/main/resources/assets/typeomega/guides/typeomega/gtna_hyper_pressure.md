---
navigation:
  title: Hyper Pressure Reactor
  icon: gtna:hyper_pressure_reactor
---

# Hyper Pressure Reactor

The **Hyper Pressure Reactor** (`noenergy`, Steam Era) converts Steam, Superheated Steam, or Water + Lava into **Dense Supercritical Steam** and **Insanely Supercritical Steam** for heavy steam machines and the **Supercritical Steam Turbine**. It is **100% optional**: safe boilers still work, while mastering pressure yields up to **4×** output and **2×** speed.

<MultiblockScene machine="gtna:hyper_pressure_reactor" />

## Rankine Superheat Curve

Below **15 MPa**, recipes run at **1.0×** baseline. Above **15 MPa**, output scales along the Rankine curve up to **4.0×** in the **24–29 MPa** sweet spot:

<Latex expr="\eta_{\text{sc}}(P) = \min\!\left(4.0,\; 0.75\left(1 - e^{-P/10}\right)\left[1 + 3.2\left(\frac{\min(P,30)}{22.1}\right)^2\right]\right)" />

## Pressure Safety & Redstone Automation

- **Pressure build:** `+0.8 MPa/s` while active (`+1.6 MPa/s` in the Compact variant); `-0.6 MPa/s` when idle.
- **Redstone comparator output:** `0..15` proportional to `pressure / 30 MPa` (signal **14** at **28 MPa**).
- **30–34 MPa (Blow-Off):** Relief valve vents `-1.2 MPa/s` with smoke and whistle warnings.
- **≥ 35 MPa (Rupture):** Triggers a localized steam burst, halts recipes for **200 ticks (10 s)**, and resets pressure to ambient (**0.1 MPa**) without destroying your base.
- **Manual Relief Valve:** Toggle the side-panel button in the controller UI to vent `-2.5 MPa/s`.
