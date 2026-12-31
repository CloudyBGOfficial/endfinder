package endfinder;

import com.mojang.brigadier.arguments.LongArgumentType;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class Mod implements ClientModInitializer {
    static List<Finder.City> cities = new ArrayList<>();
    static Finder.City target;
    private boolean open;

    @Override public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((d, access) -> d.register(
            ClientCommandManager.literal("endcity")
                .executes(c -> { open = true; return 1; })
                .then(ClientCommandManager.literal("stop").executes(c -> { target = null; return 1; }))
                .then(ClientCommandManager.literal("seed")
                    .then(ClientCommandManager.argument("seed", LongArgumentType.longArg()).executes(c -> {
                        cities = Finder.find(LongArgumentType.getLong(c, "seed"));
                        target = null;
                        c.getSource().sendFeedback(Component.literal("Found " + cities.size() + " possible end cities. Type /endcity"));
                        return 1;
                    })))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) { open = false; return; }
            if (open) { open = false; mc.setScreen(new Menu()); }
            if (target == null || mc.level.dimension() != Level.END) return;
            double dx = target.x() - mc.player.getX(), dz = target.z() - mc.player.getZ();
            double angle = Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYRot();
            int i = Math.floorMod((int) Math.round(angle / 45), 8);
            String[] arrows = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
            mc.player.displayClientMessage(Component.literal(arrows[i] + "  " + (int) Math.hypot(dx, dz)
                    + " blocks  (X " + target.x() + ", Z " + target.z() + ")"), true);
        });
    }
}
