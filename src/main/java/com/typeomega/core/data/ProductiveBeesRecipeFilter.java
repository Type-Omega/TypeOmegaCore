package com.typeomega.core.data;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

import com.typeomega.core.TypeOmegaMod;

/**
 * EN: Drops every Productive Bees recipe (D-259, D-554) so bees only enter through Type Omega's line. PB adds recipes
 * after the datapack load, so the filter runs once the server is up and again after each /reload.
 * PT: Descarta todas as receitas do Productive Bees (D-259, D-554); abelhas só entram pela linha do Type Omega. O PB
 * acrescenta receitas depois do carregamento, então o filtro roda com o servidor pronto e após cada /reload.
 * ZH: 移除 Productive Bees 的全部配方（D-259、D-554），蜜蜂只能通过 Type Omega 的线路获得。PB 在数据包加载后才添加配方，
 * 因此在服务器启动后及每次 /reload 后执行过滤。
 */
public final class ProductiveBeesRecipeFilter {

    private ProductiveBeesRecipeFilter() {}

    public static void onServerStarted(ServerStartedEvent event) {
        filter(event.getServer());
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) filter(event.getPlayerList().getServer());
    }

    public static int filter(MinecraftServer server) {
        var manager = server.getRecipeManager();
        var all = manager.getRecipes();
        var kept = all.stream().filter(r -> !"productivebees".equals(r.getId().getNamespace())).toList();
        int dropped = all.size() - kept.size();
        if (dropped > 0) {
            manager.replaceRecipes(kept);
            TypeOmegaMod.LOGGER.info("Dropped {} Productive Bees recipes (D-554)", dropped);
        }
        return dropped;
    }

    // EN: Bees live in the GT apiary (D-554): Productive Bees' nests, hives, expansion boxes, incubator and the
    // upgrades the apiary does not use only confuse the EMI list, so they are hidden there.
    // PT: As abelhas vivem no apiário GT (D-554): ninhos, colmeias, caixas de expansão, incubadora e os upgrades
    // que o apiário não usa só confundem a lista do EMI, então ficam escondidos.
    // ZH: 蜜蜂生活在 GT 蜂箱中（D-554）：Productive Bees 的巢穴、蜂箱、扩展箱、孵化器以及蜂箱用不到的升级只会让
    // EMI 列表混乱，因此隐藏。
    public static boolean hiddenInEmi(net.minecraft.resources.ResourceLocation id) {
        if (!"productivebees".equals(id.getNamespace())) return false;
        String path = id.getPath();
        if (path.startsWith("upgrade_")) return !path.equals("upgrade_base") &&
                !ApiaryUpgrades.EFFECTS.containsKey(id.toString());
        return path.endsWith("_nest") || path.endsWith("_hive") || path.contains("beehive") ||
                path.startsWith("expansion_box") || path.equals("incubator") || path.equals("nest_locator");
    }
}
