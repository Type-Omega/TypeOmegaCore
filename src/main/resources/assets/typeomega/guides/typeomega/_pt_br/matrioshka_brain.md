---
navigation:
  title: Cérebro Matrioshka
  icon: typeomega:matrioshka_brain
---

# Cérebro Matrioshka

O **Cérebro Matrioshka** envolve a estrela do Nexus em camadas concêntricas de computadores, uma por fase. Ele funciona apenas no **Sistema Nexus**.

<MultiblockScene machine="typeomega:matrioshka_brain" />

## Computação por Camada e Temperatura

Cada camada $n$ computa de acordo com o limite de Landauer:

<Latex expr="\text{CWU/t}_n \propto \frac{2^{21+n} \cdot \text{clock}}{T}" />

A temperatura da camada depende de seu raio $r$ e do multiplicador de clock:

<Latex expr="T \propto \frac{\text{clock}^{1/4}}{\sqrt{r}}" />

Camadas externas mais frias computam mais.

## Clock, Resfriamento e Inércia Térmica

- **Clock**: Ajustável em passos até o clock máximo.
- **Refrigerante**: O melhor refrigerante nas escotilhas (**Hélio Líquido**, **Hélio Superfluido** ou **Superfluido Dimensionalmente Deslocado**) puxa a temperatura $T$ da camada em direção à temperatura $T_c$ do refrigerante:

<Latex expr="T' = T_c + (T - T_c) \cdot (1 - \eta \cdot \text{suprimento})" />

- **Inércia Térmica**: As temperaturas fecham parte da diferença a cada segundo, permitindo sustentar picos curtos de clock.
- **Superaquecimento e Fratura**: Acima do limite de temperatura (elevado pela Fase 4), a camada para de computar e perde integridade por segundo (reduzida pela metade com a Fase 5). Com **0 %** de integridade, a camada fratura e permanece desligada até ser reparada com seus próprios blocos.
- **Vazio Entre Braços**: Após o vazio entre braços (via **Motor Estelar**), as camadas operam mais frias.

## Saída e Geração de $\Psi$

- Envia CWU através de **Escotilhas de Transmissão Óptica de Dados**.
- O CWU não utilizado se converte em $\Psi$:

<Latex expr="\Psi/\text{s} \propto (\text{CWU/t máx.} \times 20 - \text{CWU usado})" />
