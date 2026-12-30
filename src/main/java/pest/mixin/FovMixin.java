package pest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// FOV never changes from sprinting, speed, bows or water
@Mixin(GameRenderer.class)
public class FovMixin {
    @Inject(method = "getFov", at = @At("HEAD"), cancellable = true)
    private void fixed(float tickDelta, boolean world, CallbackInfoReturnable<Float> cir) {
        if (world) cir.setReturnValue(Minecraft.getInstance().options.fov);
    }
}
