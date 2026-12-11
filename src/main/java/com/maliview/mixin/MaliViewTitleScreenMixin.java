package com.maliview.mixin;

import com.maliview.config.MaliViewConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MaliViewTitleScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void maliview$addSettingsButton(CallbackInfo ci) {
        TitleScreen screen = (TitleScreen) (Object) this;
        Button mods = screen.children().stream()
            .filter(Button.class::isInstance)
            .map(Button.class::cast)
            .filter(b -> b.getMessage().getString().equalsIgnoreCase("Mods"))
            .findFirst().orElse(null);

        int x = mods != null ? mods.getX() + mods.getWidth() + 8 : 10;
        int y = mods != null ? mods.getY() : 10;
        if (x + 110 > screen.width) x = Math.max(5, screen.width - 115);

        ((ScreenAccessor) screen).maliview$addRenderableWidget(
            Button.builder(Component.literal("MaliView"), b ->
                Minecraft.getInstance().setScreen(new MaliViewConfigScreen())
            ).bounds(x, y, 110, 20).build()
        );
    }
}
