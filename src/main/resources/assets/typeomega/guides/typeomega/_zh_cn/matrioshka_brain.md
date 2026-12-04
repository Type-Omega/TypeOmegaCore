---
navigation:
  title: 玛特罗什卡嵌套演化算域
  icon: typeomega:matrioshka_brain
---

# 玛特罗什卡嵌套演化算域

**玛特罗什卡嵌套演化算域**以多层嵌套计算机壳层包裹 Nexus 恒星（每阶段一层），仅可在 **Nexus 星系**中运行。

<MultiblockScene machine="typeomega:matrioshka_brain" />

## 壳层算力与温度

第 $n$ 层壳层遵循朗道尔极限进行计算：

<Latex expr="\text{CWU/t}_n \propto \frac{2^{21+n} \cdot \text{clock}}{T}" />

壳层温度取决于其半径 $r$ 与时钟倍率：

<Latex expr="T \propto \frac{\text{clock}^{1/4}}{\sqrt{r}}" />

越冷的外层壳层算力越高。

## 时钟、冷却与热惯性

- **时钟倍率**：可按步长调节至最大倍率。
- **冷却剂**：舱室中品质最高的冷却剂（**液氦**、**超流氦**或**维度偏移超流体**）会将壳层温度 $T$ 拉向冷却剂温度 $T_c$：

<Latex expr="T' = T_c + (T - T_c) \cdot (1 - \eta \cdot \text{supply})" />

- **热惯性**：温度每秒只会缩小部分温差，因此可以短暂维持高时钟峰值。
- **过热与断裂**：超过温度上限（阶段 4 可提高上限）后，壳层停止计算并每秒损失完整度（阶段 5 减半）。完整度降至 **0 %** 时壳层断裂并停机，需使用对应壳层方块修复。
- **旋臂间隙**：穿过旋臂间隙（通过**恒星推进巨构**）后，壳层运行温度更低。

## 输出与 $\Psi$ 生成

- 通过**光学数据传输仓**输出 CWU。
- 未被消耗的 CWU 会转化为 $\Psi$：

<Latex expr="\Psi/\text{s} \propto (\text{max CWU/t} \times 20 - \text{CWU used})" />
