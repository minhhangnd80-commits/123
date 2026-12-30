package pest.mixin;

import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pest.State;

// records each broken block
@Mixin(ClientPlayerInteractionManager.class)
public class BreakMixin {
    @Inject(method = "finishMiningBlock", at = @At("RETURN"))
    private void count(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) State.BROKEN.add(System.currentTimeMillis());
    }
}
