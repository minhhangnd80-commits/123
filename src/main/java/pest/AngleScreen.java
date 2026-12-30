package pest;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;

// sign-like box: type "yaw,pitch" and press Enter
public class AngleScreen extends Screen {
    private TextFieldWidget input;

    @Override
    public void init() {
        input = new TextFieldWidget(0, textRenderer, width / 2 - 70, height / 2 - 10, 140, 20);
        input.setMaxLength(20);
        input.setFocused(true);
    }

    @Override
    public void tick() {
        input.tick();
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        fill(width / 2 - 100, height / 2 - 45, width / 2 + 100, height / 2 + 30, 0xE0705030);
        String now = String.format(java.util.Locale.ROOT, "Now: %.1f, %.1f",
            wrap(minecraft.player.yaw), minecraft.player.pitch);
        drawCenteredString(textRenderer, "Type yaw,pitch then Enter", width / 2, height / 2 - 38, 0xFFFFFF);
        drawCenteredString(textRenderer, now, width / 2, height / 2 - 25, 0xCCCCCC);
        input.render();
        drawCenteredString(textRenderer, "Esc to cancel", width / 2, height / 2 + 17, 0xCCCCCC);
    }

    @Override
    public void keyPressed(char typed, int key) {
        if (key == 1) { // Esc
            minecraft.openScreen(null);
        } else if (key == 28 || key == 156) { // Enter
            apply();
        } else {
            input.keyPressed(typed, key);
        }
    }

    // a bad entry leaves the box open so it can be fixed
    private void apply() {
        String[] parts = input.getText().trim().split("[,\\s]+");
        try {
            if (parts.length > 2) return;
            float yaw = Float.parseFloat(parts[0]);
            float pitch = parts.length == 2 ? Float.parseFloat(parts[1]) : minecraft.player.pitch;
            if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) return;
            minecraft.player.yaw += wrap(yaw - minecraft.player.yaw); // shortest turn
            minecraft.player.pitch = Math.max(-90, Math.min(90, pitch));
            minecraft.openScreen(null);
        } catch (NumberFormatException ignored) {
            // not a number yet
        }
    }

    private static float wrap(float degrees) {
        float d = degrees % 360;
        if (d >= 180) d -= 360;
        if (d < -180) d += 360;
        return d;
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}
