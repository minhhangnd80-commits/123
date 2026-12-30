package pest.mixin;

import java.util.Arrays;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.State;

@Mixin(GameOptions.class)
public class GameOptionsMixin {
    @Mutable @Shadow public KeyBinding[] keyBindings;

    @Inject(method = "load", at = @At("HEAD"))
    private void addKeys(CallbackInfo ci) {
        if (Arrays.asList(keyBindings).contains(State.LOCK)) return;
        int n = keyBindings.length;
        keyBindings = Arrays.copyOf(keyBindings, n + 6);
        keyBindings[n] = State.LOCK;
        keyBindings[n + 1] = State.PESTS;
        keyBindings[n + 2] = State.CHAT;
        keyBindings[n + 3] = State.SNAP;
        keyBindings[n + 4] = State.ANGLE;
        keyBindings[n + 5] = State.DUNGEON;
    }
}
