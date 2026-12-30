package pest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.State;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "updateLocalPlayerCamera", at = @At("HEAD"), cancellable = true)
    private void lockCursor(float yaw, float pitch, CallbackInfo ci) {
        if (State.locked && (Object) this == Minecraft.getInstance().player) ci.cancel();
    }
}
