<p align="center">
  <img src="docs/assets/logo.png" width="380" alt="TypeOmega Core logo" />
</p>

# TypeOmegaCore

[English](README.md) · [Português](README.pt-BR.md) · **中文**

TypeOmegaCore 是 **Type Omega** 整合包的核心模组，定位类似于 GTOCore 和 GTLCore。它只包含 Type Omega 独有的内容；可复用的机器与机制位于必需前置模组 [GregTech Nexus Addon (GTNA)](https://github.com/Type-Omega/GregTech-Nexus-Addon) 中。

基于 [GTCEu Modern 附属模板](https://github.com/GregTechCEu/GregTech-Addon-Template)开发。

社区：[Discord](https://discord.gg/TW5vugknk5) · 提问、反馈 Bug 与参与测试。

## 目标环境

- Minecraft 1.20.1，Forge 47.4.23
- GTCEu Modern 7.5.3，GTNA 0.5.1+（客户端与服务端均必需）
- Java 17
- 模组 ID：`typeomega`

## 包含内容

| 领域 | 内容 |
| --- | --- |
| 材料 | Phase Matrix 矿石（主世界，Y 40–60）、脉冲合金、导电合金（无损 4 A 线缆）、龙锭与觉醒龙锭，以及 MV 化学材料（铝酸钠、氧化铝、冰晶石、五氧化二钒等） |
| 额外形态 | 面向 Type Omega 合金的二重至五重锭、三重至五重板与超致密板 |
| Steam 机器 | Wood Retort 与 Lime Kiln（基于 Coke Oven 建造的原始多方块结构） |
| LV 机器 | Catalytic Dehydrator、Still、Fermentation Vat（LV 至 OpV）、Diaphragm Cell |
| MV 机器 | Bayer Digester、Hall-Héroult Cell、Contact Converter、Ammonia Converter（哈伯法）、Solvay Tower |
| 工具 | `RecipeExport`，用于导出所有已加载的配方、物品与流体，供整合包任务校验器使用 |

大多数多方块结构仍为暂定版本，尚未在客户端中测试。

## 构建

```sh
./gradlew runData
./gradlew runGameTestServer   # 18 Forge GameTests
./gradlew assemble            # jar in build/libs/
python3 tools/qa_static.py    # lang, overlays and jar checks
```

GameTest 位于 `src/main/java/com/typeomega/core/gametest`，因为 `runGameTestServer` 使用 `sourceSets.main`。

## 许可证

代码：LGPL-3.0，见 [LICENSE.MD](LICENSE.MD)。原创纹理：CC BY-NC-SA 4.0。第三方内容：[THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md)。贡献指南：[CONTRIBUTING.md](CONTRIBUTING.md)。
