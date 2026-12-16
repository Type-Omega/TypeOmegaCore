---
navigation:
  title: GTNA 原创特征多方块
  icon: gtna:kinetic_orbital_lance
---

# GTNA 原创特征多方块

这几座 GTNA 原创多方块将奖励工程计算与物理直觉。

## 动能轨道长矛 (`gtna:kinetic_orbital_lance`, UEV)
向卫星与小行星发射质量投射器弹丸。勘测进度随回收质量呈指数饱和：

<Latex expr="\text{survey}(B) = 1 - e^{-m_{\text{recovered}} / m_0}" />

需管理炮管温度（**2,500 K** 时哑火）、内衬磨损及装配台的质量/热量预算，以解锁 **Psyche**、**Europa** 与 **Nexus-1** 等深空目标。

<MultiblockScene machine="gtna:kinetic_orbital_lance" />

## 反物质对撞机环 (`gtna:antimatter_collider_ring`, UIV)
遵循磁刚度与束流亮度公式的环形粒子加速器：

<Latex expr="p = 0.3 \, B \, \rho, \qquad \mathcal{L} = \frac{f_{\text{rev}} \, n_b \, N^2}{4 \pi \sigma^2}" />

在液氦低温冷却不发生失超的前提下，以 **5σ** 统计显著性发现标准模型粒子。电子模式（`e+e-`）受限于 **100 GeV** 同步辐射壁垒（$E^4$）。

<MultiblockScene machine="gtna:antimatter_collider_ring" />

## 维度裂隙门 (`gtna:dimensional_rift_gate`)
在监测地震应变的同时稳定与群系绑定的维度裂隙谐波。

<MultiblockScene machine="gtna:dimensional_rift_gate" />
