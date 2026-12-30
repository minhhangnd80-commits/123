package pest.mixin;

import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// scroll long item descriptions with the mouse wheel
@Mixin(Screen.class)
public class ScreenMixin {
    @Unique private int scroll;
    @Unique private String last = "";

    @Inject(method = "handleMouse", at = @At("HEAD"))
    private void wheel(CallbackInfo ci) {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll += wheel > 0 ? 10 : -10;
    }

    @Inject(method = "renderTooltip(Ljava/util/List;II)V", at = @At("HEAD"))
    private void shift(List<?> lines, int x, int y, CallbackInfo ci) {
        String now = String.valueOf(lines);
        if (!now.equals(last)) { // new item: start from the top again
            last = now;
            scroll = 0;
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(0, scroll, 0);
    }

    @Inject(method = "renderTooltip(Ljava/util/List;II)V", at = @At("RETURN"))
    private void restore(List<?> lines, int x, int y, CallbackInfo ci) {
        GL11.glPopMatrix();
    }
}
