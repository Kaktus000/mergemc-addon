package dev.xneednoname.mergemcaddon.mixin;

import dev.xneednoname.mergemcaddon.modules.OrderBot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void onSetScreen(@Nullable Screen screen, CallbackInfo ci) {
        if (screen instanceof DialogScreen<?> && !OrderBot.shouldRenderDialog()) {
            Minecraft.getInstance().mouseHandler.grabMouse();
            ci.cancel();
        }
    }
}
