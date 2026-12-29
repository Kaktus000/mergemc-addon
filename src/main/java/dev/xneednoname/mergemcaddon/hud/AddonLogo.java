package dev.xneednoname.mergemcaddon.hud;

import dev.xneednoname.mergemcaddon.Addon;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;

public class AddonLogo extends HudElement {
    /**
     * The {@code name} parameter should be in kebab-case.
     */
    public static final HudElementInfo<AddonLogo> INFO = new HudElementInfo<>(Addon.HUD_GROUP, "brand", "Shows whats run.", AddonLogo::new);

    public AddonLogo() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        String t = "MergeMC Meteor Addon by XNeedNoName. Fully Handcoded.";
        setSize(renderer.textWidth(t, true), renderer.textHeight(true));
        renderer.quad(x, y, getWidth(), getHeight(), Color.LIGHT_GRAY);
        renderer.text(t, x, y, Color.WHITE, true);
    }
}
