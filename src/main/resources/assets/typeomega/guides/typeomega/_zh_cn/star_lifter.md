---
navigation:
  title: 恒星采掘机
  icon: typeomega:star_lifter
---

# 恒星采掘机

**恒星采掘机**（D-317）利用克里斯韦尔恒星采掘（Criswell star lifting）直接从星系恒星表面抽取物质，并将捕获的等离子体分选为各种元素。

<MultiblockScene machine="typeomega:star_lifter" />

## 采掘物理

每千克被抽离的物质都必须以 **50 %** 的效率爬出恒星的引力势阱（太阳约为 <Latex expr="e_{\odot} \approx 1.907 \times 10^{11}\;\text{J/kg}" />）：

<Latex expr="e = \frac{G M}{R}" />

随着恒星质量减少（游戏内每秒相当于 <Latex expr="10^{6}" /> 年的采掘），其光度与主序寿命按如下规律变化：

<Latex expr="L \propto M^4, \quad t \propto \frac{M}{L}" />

更轻的恒星会变得更暗、更冷，并且寿命更长。

## 运行模式与捕获

- **热风模式（阶段 1）**：加热瓣产生最高 <Latex expr="10^{11}\;\text{kg/s}" /> 的热风。
- **环流模式（阶段 2）**：赤道环流将等离子体从两极引出，速率最高可达 <Latex expr="10^{12}\;\text{kg/s}" />。
- **深层搅拌（阶段 5）**：搅拌电弧将核心的氦与金属带至表面并混入新鲜燃料；速率超过 **60 %** 会积累不稳定性。
- **极区收集杯**：可捕获 **85 %** 的被抽离物质（未安装时仅为 **15 %**）。
