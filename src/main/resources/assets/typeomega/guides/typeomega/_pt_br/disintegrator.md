---
navigation:
  title: Desintegrador de Sistemas Solares
  icon: typeomega:disintegrator
---

# Desintegrador de Sistemas Solares

O **Desintegrador de Sistemas Solares** desmonta um sistema estelar criado, camada por camada, pagando sua energia de ligação gravitacional.

<MultiblockScene machine="typeomega:disintegrator" />

## Energia de Ligação

<Latex expr="U = 2^{52}\;\text{EU} \cdot \left(\frac{M}{M_\odot}\right)^2" />

Paga pela rede Nexus a $2^{36}\;\text{EU/t}$ por fase. Extrair uma fração $f$ da massa custa:

<Latex expr="e = 1 - (1 - f)^{5/3}" />

de $U$.

## Camadas e Rendimentos

- **Crosta (até 25 %)**, **Manto (até 60 %)**, **Núcleo (até 90 %)**: Cada elemento gera $4.096 \times \%\;\text{extraído} \times (M/M_\odot) \times Z$ de pó.
- **Estrela (últimos 10 %)**: Gera **1.000.000 mB** de gás por % por $M_\odot$ (três partes de hidrogênio para uma de hélio).

## Parada e Limpeza do Sistema

Você pode escolher onde parar: parar antes da estrela mantém o sistema intacto. Extrair a estrela apaga o sistema, e seu terreno é limpo na próxima reinicialização do servidor.
