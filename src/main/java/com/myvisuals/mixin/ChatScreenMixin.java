package com.myvisuals.mixin;

import com.myvisuals.gui.HudPositionManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    protected ChatScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onChatMouseClicked(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (this.client != null) {
            int sw = this.client.getWindow().getScaledWidth();
            int sh = this.client.getWindow().getScaledHeight();
            if (HudPositionManager.getInstance().onMouseClicked(click.x(), click.y(), click.button(), sw, sh)) {
                cir.setReturnValue(true);
            }
        }
    }
}
