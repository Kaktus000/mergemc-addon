package dev.xneednoname.mergemcaddon.mixin;

import dev.xneednoname.mergemcaddon.modules.OrderBot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void hideDialog(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (Minecraft.getInstance().gui.screen() instanceof DialogScreen<?> && !OrderBot.shouldRenderDialog()) {
            ci.cancel();

        }
    }
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void hideDialogBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (Minecraft.getInstance().gui.screen() instanceof DialogScreen<?> && !OrderBot.shouldRenderDialog()) {
            ci.cancel();
        }
    }
}
