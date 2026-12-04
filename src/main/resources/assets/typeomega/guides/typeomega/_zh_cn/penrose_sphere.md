---
navigation:
  title: 彭罗斯球
  icon: typeomega:penrose_sphere
---

# 彭罗斯球

**彭罗斯球**是一座带有双倾斜彭罗斯环的测地镜面球体，用于从天然黑洞中提取超辐射自旋能量。

<MultiblockScene machine="typeomega:penrose_sphere" />

## 阶段与协同作用

- **三个阶段**：测地框架 -> 镜面面板 -> 双倾斜彭罗斯环。
- **协同关系**：环绕同一黑洞处的 **HRAE-MC**，为其提供彭罗斯能量提取份额。

## 自旋提取

- **输出功率（阶段 3）**：

<Latex expr="P = 2^{38}\;\text{EU/t} \cdot \frac{M}{M_\odot} \cdot \text{share} \cdot a" />

- **自旋与消耗**：按 **10 %** 步长调节，最高支持 $a = 0.998$。提取自旋会减慢黑洞旋转；自旋归零时输出停止（向 HRAE-MC 喂料可重新加速）。生成的 EU 直接进入 Nexus 网络。
