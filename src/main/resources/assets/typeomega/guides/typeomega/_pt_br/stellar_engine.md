---
navigation:
  title: Motor Estelar
  icon: typeomega:stellar_engine
---

# Motor Estelar

O **Motor Estelar** move o **Sistema Nexus** inteiro usando um **espelho de Shkadov** e um **motor de Caplan** ao redor de sua estrela. Funciona apenas no Sistema Nexus.

<MultiblockScene machine="typeomega:stellar_engine" />

## Mecânica de Empuxo

- **Espelho de Shkadov (Fase 2)**: Reflete a luz estelar assimetricamente de um só lado:

<Latex expr="F_{\text{Shkadov}} = 0.25 \cdot \frac{L}{c}" />

- **Motor de Caplan (Fase 4)**: Expele um jato termonuclear com velocidade de exaustão $v_e = 0.01\,c$ e fluxo máximo de massa $\dot{m} = 10^{12}\;\text{kg/s}$:

<Latex expr="F_{\text{Caplan}} = \beta \cdot \dot{m} \cdot v_e" />

- **Energia e Plasma**: Seus ímãs consomem $2^{36}\;\text{EU/t}$ da rede Nexus; sem energia, apenas o espelho empurra. Em potência máxima, gera **1.000 mB/s** de plasma de hidrogênio e **250 mB/s** de plasma de hélio.

## $\Delta v$, Fração do Jato ($\beta$) e Tensão

- **Ganho de Velocidade**:

<Latex expr="\Delta v / \text{s} = \frac{F}{M} \times 10^6\;\text{anos}" />

O $\Delta v$ acumulado pertence ao dono e nunca retrocede.
- **Fração do Jato Principal ($\beta$)**: Ajustável de **50 %** a **90 %** em passos de **5 %**; o restante retorna para empurrar a estrela.
- **Tensão**: Acima de **70 %**, o contrajato não consegue segurar a estrela, fazendo a gaiola perder até **20** de integridade por segundo (de **1.000**) em tensão máxima. Repare com blocos de nervura e aro.

## Regiões Galácticas e Bônus

Atingir novos limiares de $\Delta v$ desbloqueia regiões galácticas e eleva a era Estelar até o núcleo galáctico:

- **Borda de Órion**: Bônus de matéria elevada.
- **Vazio Entre Braços**: Camadas do Cérebro Matrioshka operam mais frias.
- **Nebulosa de Emissão**: Bônus de plasma de hidrogênio.
- **Vizinhança de Pulsar**: Neutrônio fresco.
