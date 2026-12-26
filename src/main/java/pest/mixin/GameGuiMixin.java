package pest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.State;

@Mixin(GameGui.class)
public class GameGuiMixin {
    @Unique private boolean lDown, pDown;

    @Inject(method = "render", at = @At("TAIL"))
    private void keysAndLabel(float tickDelta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        boolean l = Keyboard.isKeyDown(Keyboard.KEY_L);
        boolean p = Keyboard.isKeyDown(Keyboard.KEY_P);
        if (mc.screen == null) {
            if (l && !lDown) State.locked = !State.locked;
            if (p && !pDown) State.pests = !State.pests;
        }
        lDown = l;
        pDown = p;
        String text = (State.locked ? "Mouse locked  " : "") + (State.pests ? "Pest finder on" : "");
        if (!text.isEmpty()) mc.textRenderer.drawWithShadow(text, 4, 4, 0xFFAA00);
    }
}
