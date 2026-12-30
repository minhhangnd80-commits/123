package pest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.AngleScreen;
import pest.DungeonMap;
import pest.State;

@Mixin(GameGui.class)
public class GameGuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void keysAndLabel(float tickDelta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && mc.player != null) {
            while (State.LOCK.consumeClick()) State.locked = !State.locked;
            while (State.PESTS.consumeClick()) State.pests = !State.pests;
            while (State.CHAT.consumeClick()) State.hideChat = !State.hideChat;
            while (State.SNAP.consumeClick()) mc.player.yaw = Math.round(mc.player.yaw / 90F) * 90F;
            if (State.ANGLE.consumeClick()) mc.openScreen(new AngleScreen());
            while (State.DUNGEON.consumeClick()) State.dungeon = !State.dungeon;
            // always sprint: hold the sprint key down
            KeyBinding.set(mc.options.sprintKey.getKeyCode(), true);
        }
        String text = (State.locked ? "Mouse locked  " : "") + (State.pests ? "Pest finder on" : "");
        if (State.dungeon) text += "  Dungeon highlights on";
        if (!text.isEmpty()) mc.textRenderer.drawWithShadow(text, 4, 4, 0xFFAA00);

        if (mc.player == null) return;
        if (State.dungeon && mc.screen == null) DungeonMap.draw(mc, 4, 30);
        long old = System.currentTimeMillis() - 2000;
        while (!State.BROKEN.isEmpty() && State.BROKEN.peekFirst() < old) State.BROKEN.removeFirst();
        double dx = mc.player.x - mc.player.lastX, dz = mc.player.z - mc.player.lastZ;
        String bps = String.format(java.util.Locale.ROOT, "Broken: %.1f BPS  Speed: %.2f blocks/s",
            State.BROKEN.size() / 2.0, Math.sqrt(dx * dx + dz * dz) * 20);
        mc.textRenderer.drawWithShadow(bps, 4, 16, 0xFFFFFF);
    }
}
