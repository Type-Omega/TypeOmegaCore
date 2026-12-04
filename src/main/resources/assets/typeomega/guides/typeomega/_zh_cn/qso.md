---
navigation:
  title: 类星体湮灭炮
  icon: typeomega:qso
---

# 类星体湮灭炮

**类星体湮灭炮**是环绕类星体建造的星系尺度巨炮，标志着**终末纪元**。

<MultiblockScene machine="typeomega:qso" />

## 充能与电容泄漏

- **每秒充能输入**：

<Latex expr="\text{input} = 2^{40}\;\text{EU/t} \cdot \frac{M}{M_\odot} \cdot 20 + 2^{42}\;\text{EU} \cdot \text{draw}" />

其中 **draw** 可从 Nexus 网络在 **0** 至 **16** 之间调节。
- **电容泄漏**：每秒泄漏 **1 %**，因此充能上限为 $\text{ceiling} = \text{input} / 0.01$。

## 发射与负熵

- **发射规模（$k$）**：最高可达 $2 + \text{phases}$（最大 **7**）。
- **权衡**：更大规模的发射在瞄准上浪费更少，但充能缓慢且泄漏更多；若超过上限，则永远无法开火。
- **有限的世界负熵**：世界的负熵（总量 **100,000**）有限且由所有人共享。耗尽后（开启世界规则时），下一发便是最后一击——游戏随之结束。
