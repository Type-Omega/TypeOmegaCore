---
navigation:
  title: Reator de Hiperpressão
  icon: gtna:hyper_pressure_reactor
---

# Reator de Hiperpressão (Hyper Pressure Reactor)

O **Hyper Pressure Reactor** (`noenergy`, Era Steam) converte Vapor, Vapor Superaquecido ou Água + Lava em **Vapor Supercrítico Denso** e **Vapor Supercrítico Insano** para máquinas pesadas a vapor e para a **Turbina a Vapor Supercrítico**. Ele é **100% opcional**: caldeiras comuns continuam funcionando, mas dominar a pressão rende até **4×** de saída e **2×** de velocidade.

<MultiblockScene machine="gtna:hyper_pressure_reactor" />

## Curva de Superaquecimento Rankine

Abaixo de **15 MPa**, as receitas rodam no padrão **1,0×**. Acima de **15 MPa**, a saída escala pela curva Rankine até **4,0×** na janela ideal de **24–29 MPa**:

<Latex expr="\eta_{\text{sc}}(P) = \min\!\left(4.0,\; 0.75\left(1 - e^{-P/10}\right)\left[1 + 3.2\left(\frac{\min(P,30)}{22.1}\right)^2\right]\right)" />

## Segurança de Pressão & Automação Redstone

- **Ganho de pressão:** `+0,8 MPa/s` ativo (`+1,6 MPa/s` na versão Compacta); `-0,6 MPa/s` ocioso.
- **Sinal de comparador Redstone:** `0..15` proporcional a `pressão / 30 MPa` (sinal **14** em **28 MPa**).
- **30–34 MPa (Blow-Off):** a válvula de alívio descarrega `-1,2 MPa/s` com fumaça e apito de alerta.
- **≥ 35 MPa (Ruptura):** causa estouro localizado de vapor, pausa receitas por **200 ticks (10 s)** e zera a pressão para **0,1 MPa** sem destruir sua base.
- **Válvula Manual:** use o botão na barra lateral da UI para despressurizar a `-2,5 MPa/s`.
