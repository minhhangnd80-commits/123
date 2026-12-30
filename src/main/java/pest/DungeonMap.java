package pest;

import net.minecraft.block.material.MapColor;
import net.minecraft.client.Minecraft;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

// draws the dungeon map (last hotbar slot) on screen
public class DungeonMap {
    private static final int[] SHADES = {180, 220, 255, 135};

    public static void draw(Minecraft mc, int left, int top) {
        ItemStack stack = mc.player.inventory.items[8];
        if (stack == null || !(stack.getItem() instanceof FilledMapItem)) return;
        SavedMapData map = ((FilledMapItem) stack.getItem()).getSavedMapData(stack, mc.world);
        if (map == null) return;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glTranslatef(left, top, 0);
        GL11.glScalef(0.75F, 0.75F, 1);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glColor4f(0, 0, 0, 0.5F);
        quad(0, 0, 128, 128);
        for (int i = 0; i < 128 * 128; i++) {
            int b = map.colors[i] & 255;
            if (b / 4 == 0) continue;
            int color = MapColor.BY_ID[b / 4].color;
            float shade = SHADES[b & 3] / 255F / 255F;
            GL11.glColor4f((color >> 16 & 255) * shade, (color >> 8 & 255) * shade, (color & 255) * shade, 1);
            quad(i % 128, i / 128, 1, 1);
        }
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    private static void quad(int x, int y, int w, int h) {
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x, y + h);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x + w, y);
    }
}
