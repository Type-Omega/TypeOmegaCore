---
navigation:
  title: Supressor de Fusão
  icon: typeomega:fusion_suppressor
---

# Supressor de Fusão

O **Supressor de Fusão** amortece a fusão da estrela de seu sistema e lê seus neutrinos para pesquisa astrofísica.

<MultiblockScene machine="typeomega:fusion_suppressor" />

## Supressão, Campo e Pesquisa

- **Supressão ($S$)**: Ajustável de **0 %** a **100 %** em passos de **10 %**.
- **Pesquisa (Fase 2+)**:

<Latex expr="\text{Pesquisa/s} = 4 \cdot S \cdot \sqrt{\frac{L}{L_\odot}}" />

- **Energia do Campo e Resfriamento**: O campo de supressão consome até $2^{36}\;\text{EU/t} \cdot S \cdot \sqrt{L/L_\odot}$, resfriando a superfície da estrela para:

<Latex expr="T_{\text{superfície}} = T \cdot (1 - 0.3\,S)" />

## Déficit de Pressão do Núcleo e Colapso

- **Déficit**: Aumenta em $+(S - 50\%)/2$ por mil por segundo acima de **50 %** de supressão e recua **-5** por mil por segundo abaixo de **50 %**.
- **Déficit Total (1.000‰)**: Quando as sondas (Fase 4) estiverem construídas, uma estrela de **8 $M_\odot$** ou mais estará pronta para colapsar:
  - **Supernova**: Gera $64 \cdot M \cdot Z$ de pó de cada elemento do processo r (um décimo sem a Fase 5), deixa uma estrela de nêutrons de **1,4 $M_\odot$** e concede **2.000** de pesquisa.
  - **Buraco Negro**: **60 %** da estrela permanece como um buraco negro, concedendo **5.000** de pesquisa.
- **Flash de Hélio**: Uma estrela mais leve apenas sofre um clarão, custando **250** de integridade aos anéis (de **1.000**) e metade do déficit. Repare com blocos de anel supressor.

> [!WARNING]
> A estrela não volta depois de colapsar: faça isso apenas em um sistema descartável.
