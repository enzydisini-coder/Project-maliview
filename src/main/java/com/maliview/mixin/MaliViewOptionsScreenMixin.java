package com.maliview.mixin;

import com.maliview.config.MaliViewConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class MaliViewOptionsScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void maliview$addSettingsButton(CallbackInfo ci) {
        OptionsScreen screen = (OptionsScreen) (Object) this;
        ((ScreenAccessor) screen).maliview$addRenderableWidget(
            Button.builder(Component.literal("MaliView"), b ->
                Minecraft.getInstance().setScreen(new MaliViewConfigScreen())
            ).bounds(10, 48, 110, 20).build()
        );
    }
}
