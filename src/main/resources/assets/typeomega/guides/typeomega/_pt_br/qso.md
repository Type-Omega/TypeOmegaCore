---
navigation:
  title: Obliterador Quase-Estelar
  icon: typeomega:qso
---

# Obliterador Quase-Estelar

O **Obliterador Quase-Estelar** é uma arma do tamanho de um sistema ao redor de seu quasar, definindo a **Era Final**.

<MultiblockScene machine="typeomega:qso" />

## Carga e Vazamento do Capacitor

- **Entrada de Carga (por segundo)**:

<Latex expr="\text{entrada} = 2^{40}\;\text{EU/t} \cdot \frac{M}{M_\odot} \cdot 20 + 2^{42}\;\text{EU} \cdot \text{dreno}" />

onde **dreno** é ajustável de **0** a **16** a partir da rede Nexus.
- **Vazamento do Capacitor**: Vaza **1 %** por segundo, definindo um teto de carga em $\text{teto} = \text{entrada} / 0{,}01$.

## Disparos e Neguentropia

- **Tamanho do Disparo ($k$)**: Tamanhos até $2 + \text{fases}$ (no máximo **7**).
- **Compromisso**: Disparos maiores desperdiçam menos energia na mira, mas carregam devagar e vazam mais; acima do teto, o disparo nunca acontece.
- **Neguentropia Finita do Mundo**: A neguentropia do mundo (**100.000** de estoque) é finita e compartilhada por todos. Quando esgotada (com a regra de mundo ativa), o próximo disparo é o último—encerrando o jogo.
