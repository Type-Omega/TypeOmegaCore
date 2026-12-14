<p align="center">
  <img src="docs/assets/logo.png" width="380" alt="TypeOmega Core logo" />
</p>

# TypeOmegaCore

[English](README.md) · **Português** · [中文](README.zh-CN.md)

TypeOmegaCore é o mod principal do modpack **Type Omega**, da mesma forma que GTOCore e GTLCore são para seus packs. Ele contém apenas o que é exclusivo do Type Omega. Máquinas e mecânicas reutilizáveis ficam no [GregTech Nexus Addon (GTNA)](https://github.com/Type-Omega/GregTech-Nexus-Addon), que é uma dependência obrigatória.

Iniciado a partir do [template de addon do GTCEu Modern](https://github.com/GregTechCEu/GregTech-Addon-Template).

Comunidade: [Discord](https://discord.gg/TW5vugknk5) · dúvidas, relatos de bugs e playtest.

## Alvo

- Minecraft 1.20.1, Forge 47.4.23
- GTCEu Modern 7.5.3, GTNA 0.5.1+ (obrigatório no cliente e no servidor)
- Java 17
- Mod ID: `typeomega`

## O que tem dentro

| Área | Conteúdo |
| --- | --- |
| Materiais | Minério de Phase Matrix (Overworld, Y 40–60), Pulsating Alloy, Conductive Alloy (fio 4 A sem perda), Draconium e Awakened Draconium, os materiais químicos do MV (aluminato de sódio, alumina, criolita, V₂O₅...) |
| Formas extras | Lingotes duplos a quíntuplos, placas triplas a quíntuplas e superdensas para as ligas do Type Omega |
| Máquinas Steam | Wood Retort e Lime Kiln (multiblocks primitivos construídos sobre o Coke Oven) |
| Máquinas LV | Catalytic Dehydrator, Still, Fermentation Vat (LV a OpV), Diaphragm Cell |
| Máquinas MV | Bayer Digester, Hall-Héroult Cell, Contact Converter, Ammonia Converter (Haber-Bosch), Solvay Tower |
| Ferramentas | `RecipeExport`, que exporta toda receita, item e fluido carregado para o verificador de quests do pack |

A maioria das estruturas multiblock ainda é provisória e não foi testada no cliente ainda.

## Compilação

```sh
./gradlew runData
./gradlew runGameTestServer   # 18 Forge GameTests
./gradlew assemble            # jar in build/libs/
python3 tools/qa_static.py    # lang, overlays and jar checks
```

Os GameTests ficam em `src/main/java/com/typeomega/core/gametest`, pois `runGameTestServer` usa `sourceSets.main`.

## Licença

Código: LGPL-3.0, veja [LICENSE.MD](LICENSE.MD). Texturas originais: CC BY-NC-SA 4.0. Conteúdo de terceiros: [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md). Contribuindo: [CONTRIBUTING.md](CONTRIBUTING.md).
