---
navigation:
  title: Supracasca do Buraco Negro
  icon: typeomega:suprashell
---

# Supracasca do Buraco Negro

A **Supracasca do Buraco Negro** é um mundo-casca estático mantido ao redor do buraco negro de seu sistema. Funciona apenas onde o centro do sistema é um buraco negro.

<MultiblockScene machine="typeomega:suprashell" />

## Módulos e Espaço

- **Módulos**: Controladores de multiblocos GTCEu nos barramentos de entrada atuam como módulos, executando todos os seus tipos de receita com **64** paralelos cada.
- **Espaço**: O espaço disponível escala como $r^2$ módulos ($r$ em raios de Schwarzschild $r_s$), limitado a **64** módulos por fase construída.

## Raio e Dilatação Temporal Gravitacional

O raio da casca $r$ é ajustável de **1,5** a **20** $r_s$ em passos de **0,5** $r_s$. Os relógios rodam a:

<Latex expr="\tau = \sqrt{1 - \frac{r_s}{r}}" />

Descer matéria paga $1 - \tau$ de sua energia de repouso, então:

<Latex expr="\text{EU por receita} = \text{base} \cdot \tau" />

- **Perto**: Barato e lento, com espaço para poucos módulos.
- **Longe**: Preço cheio, relógios rápidos e espaço para centenas de módulos.
