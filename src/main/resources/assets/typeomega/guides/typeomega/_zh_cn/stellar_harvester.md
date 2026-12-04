---
navigation:
  title: 恒星收割器
  icon: typeomega:stellar_harvester
---

# 恒星收割器

**恒星收割器**加热所在星系恒星的核心，使其在数小时内燃尽一生，并将产生的能量直接输送至 **Nexus 网络**。

<MultiblockScene machine="typeomega:stellar_harvester" />

## 核心加热与燃烧倍率

核心加热 $h$ 可随阶段逐步提高，燃烧倍率按以下公式缩放：

<Latex expr="\text{boost} = (1 + h)^n" />

- **$n$**：质量不超过 **1.3** $M_\odot$ 的恒星使用质子-质子链指数，超过 **1.3** $M_\odot$ 时使用碳氮氧循环指数。

## 功率与能量预算

- **输出功率**：随恒星光度 $L/L_\odot$ 与燃烧倍率缩放，太阳光度下基准为 $2^{30}\;\text{EU/t}$。
- **总能量预算**：

<Latex expr="E_{\text{budget}} = 2^{60}\;\text{EU} \cdot \frac{M}{M_\odot} \cdot \text{fuel left}" />

加大加热只会更快烧完恒星，不会增加总能量。

## 恒星残骸

核心燃尽后，恒星将按质量坍缩（不可逆转——请在专门用于消耗的星系中使用）：
- **低于 8 $M_\odot$**：白矮星
- **8 至 20 $M_\odot$**：中子星（供**尼达维勒超级熔炉**使用）
- **高于 20 $M_\odot$**：黑洞（供 **HRAE-MC** 使用）
