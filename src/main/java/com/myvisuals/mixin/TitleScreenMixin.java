package com.myvisuals.mixin;

import com.myvisuals.gui.CustomTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void onInit(CallbackInfo ci) {
        if (!CustomTitleScreen.useVanillaMenu) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                client.setScreen(new CustomTitleScreen());
                ci.cancel();
            }
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInitTail(CallbackInfo ci) {
        if (CustomTitleScreen.useVanillaMenu) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("✦ My Visuals"), button -> {
                CustomTitleScreen.useVanillaMenu = false;
                if (this.client != null) {
                    this.client.setScreen(new CustomTitleScreen());
                }
            }).dimensions(12, 12, 100, 20).build());
        }
    }
}
