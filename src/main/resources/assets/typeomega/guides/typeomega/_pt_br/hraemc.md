---
navigation:
  title: HRAE-MC
  icon: typeomega:hraemc
---

# HRAE-MC

O **HRAE-MC** é uma usina de energia ao redor do buraco negro de seu sistema. Funciona apenas onde a estrela colapsou ou foi criada como um buraco negro.

<MultiblockScene machine="typeomega:hraemc" />

## Acreção e Alimentação

- **Alimentação**: Uma unidade é qualquer item ou **1.000 mB** de qualquer fluido. Alimentar aumenta a massa do buraco negro (elevando seu limite de Eddington) e aumenta seu spin em $2 \times 10^{-5}$ por unidade a $1\;M_\odot$.
- **Energia de Acreção**: Cada unidade gera $2^{32}\;\text{EU} \cdot \eta$, onde a eficiência $\eta$ escala com o spin $a$ (até $a = 0{,}998$).
- **Limite de Eddington**: A potência de acreção é limitada a:

<Latex expr="P_{\text{Edd}} = 2^{40}\;\text{EU/t} \cdot \frac{M}{M_\odot}" />

## Processo de Penrose, Jatos e Pesquisa

- **Processo de Penrose**: Extrai $2^{38}\;\text{EU/t} \cdot (M/M_\odot) \cdot \text{fração} \cdot a$ (ajustável em passos de **10 %**), desacelerando o spin do buraco negro.
- **Colares Polares (Fase 4)**: Capturam os jatos de Blandford-Znajek:

<Latex expr="P_{\text{jatos}} = P_{\text{acreção}} \cdot a^2" />

- **Antenas (Fase 5)**: Geram $\log_2(\text{potência}) / 4$ de pesquisa astrofísica por segundo. Todo o EU gerado vai para a rede Nexus.
