package pest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.options.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.State;

@Mixin(GameGui.class)
public class GameGuiMixin {
    @Unique private boolean lDown, pDown, hDown;

    @Inject(method = "render", at = @At("TAIL"))
    private void keysAndLabel(float tickDelta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        boolean l = Keyboard.isKeyDown(Keyboard.KEY_L);
        boolean p = Keyboard.isKeyDown(Keyboard.KEY_P);
        boolean h = Keyboard.isKeyDown(Keyboard.KEY_H);
        if (mc.screen == null) {
            if (h && !hDown) State.hideChat = !State.hideChat;
            // always sprint: hold the sprint key down
            KeyBinding.set(mc.options.sprintKey.getKeyCode(), true);
            if (l && !lDown) State.locked = !State.locked;
            if (p && !pDown) State.pests = !State.pests;
        }
        lDown = l;
        hDown = h;
        pDown = p;
        String text = (State.locked ? "Mouse locked  " : "") + (State.pests ? "Pest finder on" : "");
        if (!text.isEmpty()) mc.textRenderer.drawWithShadow(text, 4, 4, 0xFFAA00);
    }
}
