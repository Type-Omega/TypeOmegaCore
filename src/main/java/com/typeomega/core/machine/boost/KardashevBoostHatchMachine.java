package com.typeomega.core.machine.boost;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.ITieredMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * EN: Kardashev Yield Amplifier (Output Boost) exclusive to Type Omega. Scales real product outputs by era multiplier
 * (1.5x in Type 0 up to 8.0x in Type Omega) at an energy cost of (multiplier * 1.15)x EU/t, while enforcing mass
 * conservation (<= 99%) on loop reagents and spent catalysts so fixed 5% losses can never become infinite loops.
 * PT: Amplificador de Rendimento Kardashev (Output Boost) exclusivo do Type Omega. Escala saídas reais pelo
 * multiplicador da era (1,5x no Tipo 0 até 8,0x no Tipo Ômega) ao custo de (multiplicador * 1,15)x EU/t, garantindo
 * conservação de massa (<= 99%) em reagentes de loop e catalisadores gastos para que perdas de 5% nunca virem loop
 * infinito.
 * ZH: Type Omega 专属的卡尔达肖夫增产仓。按时代倍率（0 型 1.5x 至 Ω 型 8.0x）放大真实产物输出，代价为
 * (倍率 * 1.15)x EU/t，并对循环试剂与耗尽催化剂强制执行质量守恒（<= 99%），防止 5% 固定损耗变成无限循环。
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class KardashevBoostHatchMachine extends MultiblockPartMachine implements ITieredMachine {

    public static final String FIXED_FLUID_RETURNS = "typeomega_fixed_fluid_returns";

    private final int eraIndex;
    private final int tier;
    private final double multiplier;

    public KardashevBoostHatchMachine(IMachineBlockEntity holder, int eraIndex, int tier, double multiplier) {
        super(holder);
        this.eraIndex = eraIndex;
        this.tier = tier;
        this.multiplier = multiplier;
    }

    @Override
    public int getTier() {
        return tier;
    }

    public int getEraIndex() {
        return eraIndex;
    }

    public double getMultiplier() {
        return multiplier;
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public GTRecipe modifyRecipe(GTRecipe recipe) {
        if (!isPrimaryAmplifier()) {
            return recipe;
        }
        return applyBoost(recipe, multiplier);
    }

    private boolean isPrimaryAmplifier() {
        long selfPos = getPos().asLong();
        for (IMultiController controller : getControllers()) {
            for (var part : controller.getParts()) {
                if (part instanceof KardashevBoostHatchMachine other && other != this) {
                    if (other.eraIndex > this.eraIndex ||
                            (other.eraIndex == this.eraIndex && other.getPos().asLong() < selfPos)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Applies the era multiplier to non-loop outputs and scales EU/t by {@code multiplier * 1.15}.
     * Exposed as static for direct unit/GameTest verification.
     */
    public static GTRecipe applyBoost(GTRecipe recipe, double multiplier) {
        GTRecipe copy = recipe.copy();

        // Scale EU/t input
        double energyFactor = multiplier * 1.15;
        List<Content> euIn = copy.tickInputs.get(EURecipeCapability.CAP);
        if (euIn != null && !euIn.isEmpty()) {
            List<Content> scaledEu = new ArrayList<>(euIn.size());
            for (Content c : euIn) {
                if (c.content instanceof EnergyStack es) {
                    long next = Math.max(1L, (long) Math.ceil(es.voltage() * energyFactor));
                    scaledEu.add(new Content(new EnergyStack(next), c.chance, c.maxChance, c.tierChanceBoost));
                } else if (c.content instanceof Long l) {
                    long next = Math.max(1L, (long) Math.ceil(l * energyFactor));
                    scaledEu.add(new Content(next, c.chance, c.maxChance, c.tierChanceBoost));
                } else {
                    scaledEu.add(c);
                }
            }
            copy.tickInputs.put(EURecipeCapability.CAP, scaledEu);
        }

        // Collect input items & fluids for mass-conservation check
        Set<Item> inputItems = collectInputItems(recipe);
        Set<Fluid> inputFluids = collectInputFluids(recipe);

        // Scale non-loop item outputs
        List<Content> itemOut = copy.outputs.get(ItemRecipeCapability.CAP);
        if (itemOut != null && !itemOut.isEmpty()) {
            List<Content> scaledItems = new ArrayList<>(itemOut.size());
            for (Content c : itemOut) {
                if (c.content instanceof Ingredient ing && !isLoopItem(ing, inputItems)) {
                    scaledItems.add(new Content(scaleIngredient(ing, multiplier), c.chance, c.maxChance,
                            c.tierChanceBoost));
                } else {
                    scaledItems.add(c);
                }
            }
            copy.outputs.put(ItemRecipeCapability.CAP, scaledItems);
        }

        // Scale non-loop fluid outputs
        List<Content> fluidOut = copy.outputs.get(FluidRecipeCapability.CAP);
        // EN: A multi-step loop may return a fluid absent from the inputs of this step.
        // PT: Um ciclo com várias etapas pode devolver um fluido ausente nas entradas desta etapa.
        // ZH: 多步骤循环可能返还本步骤没有输入的流体。
        if (fluidOut != null && !fluidOut.isEmpty() && (recipe.data == null || !recipe.data.getBoolean(FIXED_FLUID_RETURNS))) {
            List<Content> scaledFluids = new ArrayList<>(fluidOut.size());
            for (Content c : fluidOut) {
                if (c.content instanceof FluidIngredient fing && !isLoopFluid(fing, inputFluids)) {
                    scaledFluids.add(new Content(scaleFluidIngredient(fing, multiplier), c.chance, c.maxChance,
                            c.tierChanceBoost));
                } else {
                    scaledFluids.add(c);
                }
            }
            copy.outputs.put(FluidRecipeCapability.CAP, scaledFluids);
        }

        return copy;
    }

    private static Set<Item> collectInputItems(GTRecipe recipe) {
        Set<Item> set = new HashSet<>();
        List<Content> inputs = recipe.inputs.get(ItemRecipeCapability.CAP);
        if (inputs == null) return set;
        for (Content c : inputs) {
            if (c.content instanceof Ingredient ing) {
                for (ItemStack stack : ing.getItems()) {
                    set.add(stack.getItem());
                }
            }
        }
        return set;
    }

    private static Set<Fluid> collectInputFluids(GTRecipe recipe) {
        Set<Fluid> set = new HashSet<>();
        List<Content> inputs = recipe.inputs.get(FluidRecipeCapability.CAP);
        if (inputs == null) return set;
        for (Content c : inputs) {
            if (c.content instanceof FluidIngredient fing) {
                for (FluidStack stack : fing.getStacks()) {
                    set.add(stack.getFluid());
                }
            }
        }
        return set;
    }

    private static boolean isLoopItem(Ingredient ing, Set<Item> inputItems) {
        for (ItemStack stack : ing.getItems()) {
            if (inputItems.contains(stack.getItem())) return true;
            var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (key != null && key.getPath().contains("spent_")) return true;
        }
        return false;
    }

    private static boolean isLoopFluid(FluidIngredient fing, Set<Fluid> inputFluids) {
        for (FluidStack stack : fing.getStacks()) {
            if (inputFluids.contains(stack.getFluid())) return true;
        }
        return false;
    }

    private static Ingredient scaleIngredient(Ingredient ing, double multiplier) {
        if (ing instanceof SizedIngredient sized) {
            int next = Math.max(1, (int) Math.round(sized.getAmount() * multiplier));
            return SizedIngredient.create(sized.getInner(), next);
        }
        ItemStack[] items = ing.getItems();
        if (items.length > 0) {
            int next = Math.max(1, (int) Math.round(items[0].getCount() * multiplier));
            return SizedIngredient.create(ing, next);
        }
        return ing;
    }

    private static FluidIngredient scaleFluidIngredient(FluidIngredient fing, double multiplier) {
        int next = Math.max(1, (int) Math.round(fing.getAmount() * multiplier));
        FluidIngredient copy = fing.copy();
        copy.setAmount(next);
        return copy;
    }
}
