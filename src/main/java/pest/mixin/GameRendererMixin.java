package pest.mixin;

import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pest.State;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique private static final Pattern PESTS = Pattern.compile(
        "\\b(fly|cricket|locust|rat|mosquito|earthworm|mite|moth|slug|beetle|firefly|dragonfly|praying mantis|field mouse)\\b",
        Pattern.CASE_INSENSITIVE);

    @Inject(method = "render(IFJ)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/render/GameRenderer;renderItemInHand(FI)V"))
    private void drawPests(int pass, float delta, long time, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Entity cam = mc.getCamera();
        if (!State.pests || mc.world == null || cam == null) return;

        double cx = cam.lastX + (cam.x - cam.lastX) * delta;
        double cy = cam.lastY + (cam.y - cam.lastY) * delta;
        double cz = cam.lastZ + (cam.z - cam.lastZ) * delta;
        double yaw = Math.toRadians(cam.yaw), pitch = Math.toRadians(cam.pitch);
        double sx = -Math.sin(yaw) * Math.cos(pitch);
        double sy = cam.getEyeHeight() - Math.sin(pitch);
        double sz = Math.cos(yaw) * Math.cos(pitch);

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glLineWidth(2);
        GL11.glColor4f(1, 0.2F, 0.2F, 1);

        for (Object o : mc.world.entities) {
            Entity e = (Entity) o;
            if (e instanceof PlayerEntity) continue;
            String name = e.getName().replaceAll("\u00a7.", "");
            if (!PESTS.matcher(name).find()) continue;

            double x = e.lastX + (e.x - e.lastX) * delta - cx;
            double y = e.lastY + (e.y - e.lastY) * delta - cy;
            double z = e.lastZ + (e.z - e.lastZ) * delta - cz;

            GL11.glBegin(GL11.GL_LINES);
            // tracer
            GL11.glVertex3d(sx, sy, sz);
            GL11.glVertex3d(x, y - 0.5, z);
            // 12 box edges
            for (int i = 0; i < 4; i++) {
                double a = (i & 1) - 0.5, b = (i >> 1) - 0.5;
                GL11.glVertex3d(x - 0.5, y + a - 0.5, z + b);
                GL11.glVertex3d(x + 0.5, y + a - 0.5, z + b);
                GL11.glVertex3d(x + a, y - 1, z + b);
                GL11.glVertex3d(x + a, y, z + b);
                GL11.glVertex3d(x + a, y + b - 0.5, z - 0.5);
                GL11.glVertex3d(x + a, y + b - 0.5, z + 0.5);
            }
            GL11.glEnd();
        }
        GL11.glPopAttrib();
    }
}
