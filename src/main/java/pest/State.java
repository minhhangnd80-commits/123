package pest;

import java.util.ArrayDeque;
import net.minecraft.client.options.KeyBinding;

public class State {
    public static boolean locked, pests, hideChat, dungeon;
    public static final ArrayDeque<Long> BROKEN = new ArrayDeque<Long>();

    // shown under "Pest Finder" in Controls
    public static final KeyBinding LOCK = key("Lock cursor", 38); // L
    public static final KeyBinding PESTS = key("Toggle pest finder", 25); // P
    public static final KeyBinding CHAT = key("Hide chat", 35); // H
    public static final KeyBinding SNAP = key("Snap to 90 degrees", 19); // R
    public static final KeyBinding ANGLE = key("Type yaw and pitch", 37); // K

    public static final KeyBinding DUNGEON = key("Dungeon highlights", 36); // J

    private static KeyBinding key(String name, int code) {
        return new KeyBinding(name, code, "Pest Finder");
    }
}
