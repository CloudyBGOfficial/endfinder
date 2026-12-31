package endfinder;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class Menu extends Screen {
    private boolean all;
    private int page;
    private Finder.City selected;
    private List<Finder.City> sorted = new ArrayList<>();

    Menu() { super(Component.literal("End City Finder")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 95; }
    private int pages() { return Math.max(1, (sorted.size() + 3) / 4); }

    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(left() + x, top() + y, w, 20).build());
    }

    @Override protected void init() {
        double px = minecraft.player.getX(), pz = minecraft.player.getZ();
        sorted = new ArrayList<>(Mod.cities);
        sorted.sort(Comparator.comparingInt(c -> c.distance(px, pz)));
        if (selected == null && !sorted.isEmpty()) selected = sorted.get(0);
        button("X", 294, 6, 20, this::onClose);
        button("Nearest City", 8, 32, 148, () -> { all = false; selected = sorted.isEmpty() ? null : sorted.get(0); rebuildWidgets(); });
        button("All Cities", 164, 32, 148, () -> { all = true; rebuildWidgets(); });
        button("Go To Location", 8, 162, all ? 100 : 304, () -> { Mod.target = selected; onClose(); });
        if (!all) return;
        for (int i = 0; i < 4 && page * 4 + i < sorted.size(); i++) {
            Finder.City c = sorted.get(page * 4 + i);
            String mark = c.equals(selected) ? "> " : "";
            button(mark + "#" + (page * 4 + i + 1) + "  X: " + c.x() + ", Z: " + c.z() + "  (" + c.distance(px, pz) + " m)",
                    8, 58 + i * 25, 304, () -> { selected = c; rebuildWidgets(); });
        }
        button("<", 120, 162, 50, () -> { if (page > 0) page--; rebuildWidgets(); });
        button(">", 262, 162, 50, () -> { if (page < pages() - 1) page++; rebuildWidgets(); });
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        g.fill(left() - 1, top() - 1, left() + 321, top() + 191, 0xFF9B59D0);
        g.fill(left(), top(), left() + 320, top() + 190, 0xF0120A1F);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawCenteredString(font, "End City Finder", width / 2, top() + 12, 0xFFC77DFF);
        if (sorted.isEmpty()) {
            g.drawCenteredString(font, "Type /endcity seed <number> first", width / 2, top() + 100, 0xFFFFFFFF);
        } else if (all) {
            g.drawCenteredString(font, (page + 1) + " / " + pages(), left() + 216, top() + 168, 0xFFFFFFFF);
        } else if (selected != null) {
            g.drawCenteredString(font, "Nearest End City", width / 2, top() + 70, 0xFFC77DFF);
            g.drawCenteredString(font, "X: " + selected.x() + "   Z: " + selected.z(), width / 2, top() + 95, 0xFFFFFFFF);
            g.drawCenteredString(font, "Distance: " + selected.distance(minecraft.player.getX(), minecraft.player.getZ()) + " blocks",
                    width / 2, top() + 115, 0xFFFFFFFF);
        }
    }
}
