---
navigation:
  title: Colhedora Estelar
  icon: typeomega:stellar_harvester
---

# Colhedora Estelar

A **Colhedora Estelar** aquece o núcleo da estrela de seu sistema até que ela queime toda a sua vida útil em horas, enviando a energia resultante diretamente para a **rede Nexus**.

<MultiblockScene machine="typeomega:stellar_harvester" />

## Aquecimento do Núcleo e Impulso de Queima

O aquecimento do núcleo h pode ser elevado por fase em passos. A taxa de queima escala como:

<Latex expr="\text{impulso} = (1 + h)^n" />

- **n**: Expoente da cadeia próton-próton para estrelas até **1,3** M☉, e expoente do ciclo CNO acima de **1,3** M☉.

## Potência e Orçamento de Energia

- **Potência Gerada**: Escala com a luminosidade estelar L/L☉ e o impulso de queima, partindo de 2³⁰ EU/t na luminosidade solar.
- **Orçamento Total**:

<Latex expr="E_{\text{orçamento}} = 2^{60}\;\text{EU} \cdot \frac{M}{M_\odot} \cdot \text{combustível restante}" />

Aquecer mais forte queima a estrela mais rápido, nunca gerando mais energia total.

## Remanescentes Estelares

Quando o núcleo se esgota, a estrela colapsa de acordo com sua massa (isso é irreversível—use um sistema descartável):
- **Abaixo de 8 M☉**: Anã Branca
- **De 8 a 20 M☉**: Estrela de Nêutrons (alimenta a **Hiperforja Nidavellir**)
- **Acima de 20 M☉**: Buraco Negro (alimenta o **HRAE-MC**)
