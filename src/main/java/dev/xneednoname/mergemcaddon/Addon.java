package dev.xneednoname.mergemcaddon;

import dev.xneednoname.mergemcaddon.hud.AddonLogo;
import dev.xneednoname.mergemcaddon.modules.ChunkMiner;
import com.mojang.logging.LogUtils;
import dev.xneednoname.mergemcaddon.modules.OrderBot;
import dev.xneednoname.mergemcaddon.util.Market;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.network.MeteorExecutor;
import org.slf4j.Logger;


public class Addon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("MergeMC Addon");
    public static final HudGroup HUD_GROUP = new HudGroup("MergeMC");
    @Override
    public void onInitialize() {
        LOG.info("Initializing MergeMC Meteor Addon");
        Modules.get().add(new ChunkMiner());
        Modules.get().add(new OrderBot());
        Hud.get().register(AddonLogo.INFO);
        MeteorClient.EVENT_BUS.subscribe(Market.class);
        LOG.info("Starting initial Price Json Download");
        MeteorExecutor.execute(() -> {
            try {
                Market.downloadPriceJson();
            } catch (Exception e) {
                LOG.error(e.toString());
            }
        });
    }
    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "dev.xneednoname.mergemcaddon";
    }

}
