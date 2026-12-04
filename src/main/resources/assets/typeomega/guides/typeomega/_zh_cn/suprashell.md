---
navigation:
  title: 黑洞超壳
  icon: typeomega:suprashell
---

# 黑洞超壳

**黑洞超壳**是悬停在星系黑洞周围的静态壳层世界，仅在星系中心为黑洞时运行。

<MultiblockScene machine="typeomega:suprashell" />

## 模块与空间

- **模块**：放入输入总线的 GTCEu 多方块控制器将作为模块运行其全部配方类型，每个提供 **64** 并行。
- **空间**：可用空间按 $r^2$ 个模块缩放（$r$ 以史瓦西半径 $r_s$ 计），每建成一个阶段上限为 **64** 个模块。

## 半径与引力时间膨胀

壳层半径 $r$ 可在 **1.5** 至 **20** $r_s$ 之间以 **0.5** $r_s$ 为步长调节。时钟速率为：

<Latex expr="\tau = \sqrt{1 - \frac{r_s}{r}}" />

下放物质需支付 $1 - \tau$ 的静质能，因此：

<Latex expr="\text{EU per recipe} = \text{base} \cdot \tau" />

- **近处**：耗能低但运行慢，容纳模块少。
- **远处**：全额耗能，时钟快，可容纳数百个模块。
