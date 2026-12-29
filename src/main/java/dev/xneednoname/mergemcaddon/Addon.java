package dev.xneednoname.mergemcaddon;

import dev.xneednoname.mergemcaddon.hud.AddonLogo;
import dev.xneednoname.mergemcaddon.modules.ChunkMiner;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class Addon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("MergeMC Addon");
    public static final HudGroup HUD_GROUP = new HudGroup("MergeMC");

    @Override
    public void onInitialize() {
        LOG.info("Initializing MergeMC Meteor Addon");
        Modules.get().add(new ChunkMiner());
        Hud.get().register(AddonLogo.INFO);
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
