package com.typeomega.core.mixin.kardashev;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.multiblock.steam.LargeBoilerMachine;

import net.minecraftforge.fml.ModList;

import com.raishxn.gtna.common.machine.multiblock.part.steam.WirelessSteamOutputHatch;
import com.typeomega.core.kardashev.KardashevLedger;
import com.typeomega.core.kardashev.KardashevSource;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * EN: Wireless ingress already meters its accepted steam; reserve that share until dispatch. Leave the boiler's
 * existing gross credit for all other steam (including unmatched output) unchanged.
 * PT: A rede já mede o vapor aceito na entrada; reserva essa parcela até o envio. O crédito bruto da caldeira
 * para o restante (inclusive a saída recusada) não muda.
 * ZH: 无线网络在入网时计量；已排入无线仓的部分留待发送，其余蒸汽保留锅炉原有毛计量（包括未接收的输出）。
 */
@Mixin(value = LargeBoilerMachine.class, remap = false)
public abstract class LargeBoilerMachineMixin {

    @Shadow
    private int steamGenerated;

    @Unique
    private int typeomega$unmeteredSteam;

    @Inject(method = "updateCurrentTemperature", at = @At("HEAD"))
    private void typeomega$startPulse(CallbackInfo ci) {
        typeomega$unmeteredSteam = 0;
    }

    @Inject(method = "updateCurrentTemperature",
            at = @At(value = "FIELD",
                     target = "Lcom/gregtechceu/gtceu/common/machine/multiblock/steam/LargeBoilerMachine;steamGenerated:I",
                     opcode = Opcodes.PUTFIELD,
                     ordinal = 1,
                     shift = At.Shift.AFTER))
    private void typeomega$capturePulse(CallbackInfo ci) {
        typeomega$unmeteredSteam = steamGenerated;
    }

    @Redirect(method = "updateCurrentTemperature",
              at = @At(value = "INVOKE",
                       target = "Lcom/gregtechceu/gtceu/api/capability/recipe/IRecipeHandler;handleRecipe(Lcom/gregtechceu/gtceu/api/capability/recipe/IO;Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;Ljava/util/List;Z)Ljava/util/List;",
                       ordinal = 1))
    private List<?> typeomega$queueOutput(IRecipeHandler<?> handler, IO io, GTRecipe recipe, List<?> left,
                                          boolean simulate) {
        if (!simulate && io == IO.OUT && handler instanceof NotifiableFluidTank tank && ModList.get().isLoaded("gtna") &&
                tank.getMachine() instanceof WirelessSteamOutputHatch) {
            int before = tank.getFluidInTank(0).getAmount();
            var remainder = handler.handleRecipe(io, recipe, left, false);
            typeomega$unmeteredSteam -= tank.getFluidInTank(0).getAmount() - before;
            return remainder;
        }
        return handler.handleRecipe(io, recipe, left, simulate);
    }

    @Inject(method = "updateCurrentTemperature", at = @At("RETURN"))
    private void typeomega$finishPulse(CallbackInfo ci) {
        if (typeomega$unmeteredSteam > 0) {
            KardashevLedger.recordSteam(((MetaMachine) (Object) this).getOwnerUUID(), typeomega$unmeteredSteam,
                    KardashevSource.BOILER);
        }
    }
}
