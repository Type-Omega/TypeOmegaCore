---
navigation:
  title: 恒星舱
  icon: typeomega:stellar_chamber
---

# 恒星舱

**恒星舱**（D-472 / D-473）用于约束团队的恒星，并根据恒星的类型与质量提供每秒的**操控预算**。同一时刻每颗恒星只能由一座激活的恒星舱约束。

<MultiblockScene machine="typeomega:stellar_chamber" />

## 操控预算

每种恒星类型在标称质量 <Latex expr="M_{kind}" /> 下具有标称预算 <Latex expr="B_{kind}" />（单位/秒）：

| 恒星类型 | 标称预算（单位/秒） |
| --- | --- |
| 红矮星 | 2 |
| 白矮星 | 3 |
| 黄矮星 | 4 |
| 白星 | 6 |
| 中子星 | 8 |
| 蓝巨星 | 10 |
| 黑洞 | 12 |

总预算随恒星质量 <Latex expr="M" /> 的平方根增长：

<Latex expr="B = B_{kind} \cdot \sqrt{\frac{M}{M_{kind}}} \cdot m_{BVI}" />

其中解锁 **Barrow BVI-** 后 <Latex expr="m_{BVI} = 2" />（否则为 <Latex expr="1" />）。

## 按比例分摊与无恒星舱惩罚

连接的巨构每秒上报其操控需求 <Latex expr="D" />。当总需求超出预算时，所有已连接的巨构会按相同比例降速，而不会摧毁恒星：

<Latex expr="S = \min\!\left(1,\; \frac{B}{D}\right)" />

在没有恒星舱的情况下（因为恒星舱需要 **Barrow BV-**，而 I 型巨构在此之前就要使用恒星），巨构在母星上仅以 **25 %** 的产出运行。

## Barrow 里程碑

- **BV-**：解锁恒星约束（恒星舱）。
- **BVI-**：使所有恒星的操控预算翻倍。
- **BΩ-**：解锁改变恒星类型。
