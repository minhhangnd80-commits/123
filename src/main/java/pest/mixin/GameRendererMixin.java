package pest.mixin;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Text;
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
        if (!(State.pests || State.dungeon) || mc.world == null || cam == null) return;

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

        if (State.pests) drawPlots(mc, cx, cy, cz);

        for (Object o : mc.world.entities) {
            Entity e = (Entity) o;
            if (e instanceof PlayerEntity) continue;
            String name = e.getName().replaceAll("\u00a7.", "");
            // box from y + low, this tall; tracer to its middle
            double low = -1, tall = 1;
            boolean tracer = true;
            if (State.dungeon && (name.contains("Wither Key") || name.contains("Blood Key"))) {
                GL11.glColor4f(0.2F, 1, 0.2F, 1);
                low = 1;
            } else if (State.dungeon && name.contains("\u272e")) { // starred mob nametag
                GL11.glColor4f(1, 1, 0.2F, 1);
                low = -2;
                tall = 2;
                tracer = false;
            } else if (State.dungeon && e instanceof BatEntity) {
                GL11.glColor4f(0.2F, 0.8F, 1, 1);
                low = 0;
                tracer = false;
            } else if (State.dungeon && e instanceof ItemEntity && (name.equals("item.item.skull.char")
                    || name.equals("item.item.shears") || name.equals("item.item.monsterPlacer"))) {
                GL11.glColor4f(0.8F, 0.3F, 1, 1); // secret item on the ground
                low = 0;
                tall = 0.5;
                tracer = false;
            } else if (State.pests && PESTS.matcher(name).find()) {
                GL11.glColor4f(1, 0.2F, 0.2F, 1);
            } else {
                continue;
            }

            double x = e.lastX + (e.x - e.lastX) * delta - cx;
            double y = e.lastY + (e.y - e.lastY) * delta - cy;
            double z = e.lastZ + (e.z - e.lastZ) * delta - cz;

            GL11.glBegin(GL11.GL_LINES);
            if (tracer) {
                GL11.glVertex3d(sx, sy, sz);
                GL11.glVertex3d(x, y + low + tall / 2, z);
            }
            // 12 box edges
            double bottom = y + low, top = bottom + tall;
            for (int i = 0; i < 4; i++) {
                double a = (i & 1) - 0.5, b = (i >> 1) - 0.5;
                double h = (i >> 1) == 0 ? bottom : top;
                GL11.glVertex3d(x - 0.5, h, z + a);
                GL11.glVertex3d(x + 0.5, h, z + a);
                GL11.glVertex3d(x + a, bottom, z + b);
                GL11.glVertex3d(x + a, top, z + b);
                GL11.glVertex3d(x + a, h, z - 0.5);
                GL11.glVertex3d(x + a, h, z + 0.5);
            }
            GL11.glEnd();
        }
        GL11.glPopAttrib();
    }

    // plot 1-24, as column and row of the 5x5 garden grid
    @Unique private static final String GRID = "21 12 23 32 11 31 13 33 20 02 42 24 10 30 01 41 03 43 14 34 00 40 04 44";

    // the Tab list shows infested plots as "Plots: 1, 2 x3"
    @Unique
    private void drawPlots(Minecraft mc, double cx, double cy, double cz) {
        if (mc.player == null) return;
        for (Object o : mc.player.networkHandler.getOnlinePlayers()) {
            PlayerInfo info = (PlayerInfo) o;
            String line = info.getDisplayName() != null ? plain(info.getDisplayName())
                : Team.getMemberDisplayName(info.getTeam(), info.getProfile().getName());
            line = line.replaceAll("\u00a7.", "").trim();
            if (!line.startsWith("Plots:")) continue;
            for (String entry : line.substring(6).split(",")) {
                Matcher m = Pattern.compile("^(\\d{1,2})(\\s*[xX]\\s*\\d+)?$").matcher(entry.trim());
                if (!m.find()) continue;
                int plot = Integer.parseInt(m.group(1));
                if (plot < 1 || plot > 24) continue;
                int at = (plot - 1) * 3;
                border((GRID.charAt(at) - '0') * 96 - cx, 67 - cy, (GRID.charAt(at + 1) - '0') * 96 - cz);
            }
        }
    }

    // reads the text without relying on a mapped method name
    @Unique
    private String plain(Text text) {
        String best = "";
        for (Method method : Text.class.getMethods()) {
            if (method.getReturnType() != String.class || method.getParameterTypes().length != 0) continue;
            try {
                String value = ((String) method.invoke(text)).replaceAll("\u00a7.", "");
                if (value.length() > best.length()) best = value;
            } catch (ReflectiveOperationException ignored) {
                // try the next method
            }
        }
        return best;
    }

    @Unique
    private void border(double x, double y, double z) {
        GL11.glColor4f(1, 0.67F, 0, 1);
        GL11.glBegin(GL11.GL_LINES);
        for (int i = 0; i < 96; i += 8) {
            double[][] posts = {{x + i, z}, {x + 96, z + i}, {x + 96 - i, z + 96}, {x, z + 96 - i}};
            for (double[] p : posts) {
                GL11.glVertex3d(p[0], y, p[1]);
                GL11.glVertex3d(p[0], y + 33, p[1]);
            }
        }
        for (int h = 0; h <= 33; h += 33) {
            double[][] c = {{x, z}, {x + 96, z}, {x + 96, z + 96}, {x, z + 96}};
            for (int i = 0; i < 4; i++) {
                GL11.glVertex3d(c[i][0], y + h, c[i][1]);
                GL11.glVertex3d(c[(i + 1) % 4][0], y + h, c[(i + 1) % 4][1]);
            }
        }
        GL11.glEnd();
    }
}
