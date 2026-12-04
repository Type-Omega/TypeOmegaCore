---
navigation:
  title: 尤克特拉希尔兰花
  icon: typeomega:yggdrasil
---

# 尤克特拉希尔兰花

**尤克特拉希尔兰花**是一颗被六边形玻璃外壳包裹、内部播种了悬浮花园的气态巨行星，使用输入总线中的种子运行**温室**配方。

<MultiblockScene machine="typeomega:yggdrasil" />

## 并行与生物质

- 每建成一个阶段提供 **256** 并行。
- 每次收获额外产出 **100 mB** 生物质。
- EU 来自 Nexus 网络，与基础配方相同。

## 花园深度与生长率

花园深度 $z$ 可在 **0** 至 **8** 个标高之间以 **0.5** 为步长调节。光照向下衰减，而碳浓度向下升高：

<Latex expr="I = L \cdot e^{-z}, \quad c = 0.05 \cdot e^{z}" />

<Latex expr="\text{growth} = \frac{I}{I + 0.3} \cdot \frac{c}{c + 1.0}" />

收获速率为 $10 \times \text{growth}$。最佳深度为：

<Latex expr="z^* = \frac{1}{2} \ln\!\left(\frac{L \cdot K_C}{c_0 \cdot K_I}\right)" />

恒星越亮，最佳深度越深。
