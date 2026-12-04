---
navigation:
  title: HRAE-MC
  icon: typeomega:hraemc
---

# HRAE-MC

**HRAE-MC** 是围绕星系黑洞建造的发电巨构，仅在恒星坍缩或本身作为黑洞诞生的星系中运行。

<MultiblockScene machine="typeomega:hraemc" />

## 吸积与喂料

- **喂料**：1 单位为任意物品或 **1,000 mB** 任意流体。喂料会增加黑洞质量（从而提高爱丁顿极限），并在 $1\;M_\odot$ 时使自旋每单位增加 $2 \times 10^{-5}$。
- **吸积能量**：每单位产出 $2^{32}\;\text{EU} \cdot \eta$，效率 $\eta$ 随自旋 $a$ 提高（最高 $a = 0.998$）。
- **爱丁顿极限**：吸积功率上限为：

<Latex expr="P_{\text{Edd}} = 2^{40}\;\text{EU/t} \cdot \frac{M}{M_\odot}" />

## 彭罗斯过程、喷流与研究

- **彭罗斯过程**：提取 $2^{38}\;\text{EU/t} \cdot (M/M_\odot) \cdot \text{share} \cdot a$（按 **10 %** 步长调节），同时消耗黑洞自旋。
- **极区项圈（阶段 4）**：捕获布兰福德-日纳杰克喷流：

<Latex expr="P_{\text{jets}} = P_{\text{accretion}} \cdot a^2" />

- **天线（阶段 5）**：每秒产出 $\log_2(\text{power}) / 4$ 点天体物理研究。所有生成的 EU 均送入 Nexus 网络。
