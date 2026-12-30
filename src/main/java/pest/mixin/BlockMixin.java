package pest.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.WheatBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 1.12 crop hitbox heights
@Mixin(Block.class)
public class BlockMixin {
    @Shadow protected void setShape(float x1, float y1, float z1, float x2, float y2, float z2) {}

    @Inject(method = "updateShape", at = @At("TAIL"))
    private void cropHeight(WorldView world, BlockPos pos, CallbackInfo ci) {
        Object self = this;
        if (self instanceof WheatBlock) { // also carrots and potatoes
            if (world.getBlockState(pos).getBlock() != self) return;
            int age = (Integer) world.getBlockState(pos).get(WheatBlock.AGE);
            setShape(0, 0, 0, 1, (age + 1) * 0.125F, 1);
        } else if (self instanceof NetherWartBlock) {
            if (world.getBlockState(pos).getBlock() != self) return;
            int age = (Integer) world.getBlockState(pos).get(NetherWartBlock.AGE);
            setShape(0, 0, 0, 1, 0.3125F + age * 0.1875F, 1);
        }
    }
}
