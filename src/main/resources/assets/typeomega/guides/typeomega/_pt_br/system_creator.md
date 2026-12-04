---
navigation:
  title: Criador de Sistemas Interestelares
  icon: typeomega:system_creator
---

# Criador de Sistemas Interestelares

O **Criador de Sistemas Interestelares** reúne uma nuvem de hidrogênio, a colapsa e acende uma nova estrela em um novo sistema estelar.

<MultiblockScene machine="typeomega:system_creator" />

## Coleta, Custo e Colapso

- **Nuvem de Hidrogênio**: Requer $M \times 1.000.000\;\text{mB}$ de hidrogênio (plasma de hidrogênio conta **10×**), coletado a até **50.000 mB/s**.
- **Custo**: Custa $\Psi = 2^{20} \cdot M \cdot Z$ e $16 \cdot M \cdot Z$ de pó de ferro.
- **Colapso**: Colapsa em seu tempo de queda livre, de **20 s** a **300 s**. Dispersar uma nuvem perde o que foi coletado e o $\Psi$ gasto.

## Ignição e Tipos de Estrela

- **Vela de Fusão (Fase 3)**: Paga $E \propto M^2 / R$ (com base $2^{41}\;\text{EU}$) ao longo de **20 s**; sem ela, apenas uma **Anã Vermelha** acende.
- **Tipos de Estrela**: Pode criar **Anã Vermelha**, **Anã Amarela**, **Estrela Branca**, **Gigante Azul**, **Estrela de Nêutrons** ou **Buraco Negro**.
- **Remanescentes**: Remanescentes são calculados pela lente a **4×** o $\Psi$.
- **Metalicidade ($Z$)**: Varia de **0,5×** a **3×** o Sol, definindo o quão rico é o sistema.

## Sistemas e Era Dimensional

Cada estrela se torna um sistema próprio, acessível pela plataforma de pouso do controlador. Criar sistemas avança a **Era Dimensional**:
- **Tipo I**: **1** sistema
- **Tipo II**: **3** sistemas
- **Tipo III**: **6** sistemas
