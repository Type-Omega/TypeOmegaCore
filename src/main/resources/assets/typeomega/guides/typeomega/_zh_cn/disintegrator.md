---
navigation:
  title: 星系解体器
  icon: typeomega:disintegrator
---

# 星系解体器

**星系解体器**通过支付引力结合能，逐层拆解你所创造的恒星系。

<MultiblockScene machine="typeomega:disintegrator" />

## 结合能

<Latex expr="U = 2^{52}\;\text{EU} \cdot \left(\frac{M}{M_\odot}\right)^2" />

由 Nexus 网络按每阶段 $2^{36}\;\text{EU/t}$ 支付。剥离质量份额 $f$ 需消耗 $U$ 的：

<Latex expr="e = 1 - (1 - f)^{5/3}" />

## 层级与产出

- **地壳（至 25 %）**、**地幔（至 60 %）**、**地核（至 90 %）**：每种元素产出 $4{,}096 \times \%\;\text{taken} \times (M/M_\odot) \times Z$ 份粉末。
- **恒星（最后 10 %）**：每 $M_\odot$ 每 % 产出 **1,000,000 mB** 气体（氢与氦比例为 3:1）。

## 停止与星系清除

你可以选择停止的位置：在恒星之前停止会保留该星系。拆解恒星会抹除该星系，其地形将在下次服务器重启时清除。
