package pest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.State;

@Mixin(ChatGui.class)
public class ChatGuiMixin {
    // chat still shows while a screen is open, such as when typing
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void hide(int ticks, CallbackInfo ci) {
        if (State.hideChat && Minecraft.getInstance().screen == null) ci.cancel();
    }
}
