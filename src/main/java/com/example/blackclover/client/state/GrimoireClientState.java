package com.example.blackclover.client.state;

import com.example.blackclover.item.GrimoireItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

/** Client-only state. Slot re-entry triggers a 9-tick page sweep before READY. */
public final class GrimoireClientState {
    public enum Phase { HIDDEN, PAGE_SWEEP, READY }
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static boolean selectorOpen;
    private static int selectedNode = -1;
    private static final class State { int lastSlot = -1; int timer; Phase phase = Phase.HIDDEN; }

    public static boolean isGrimoire(ItemStack stack) { return stack.getItem() instanceof GrimoireItem; }
    public static boolean isHoldingGrimoire(Player player) { return isGrimoire(player.getMainHandItem()); }
    public static Phase phase(Player player) { return STATES.computeIfAbsent(player.getUUID(), k -> new State()).phase; }
    public static float pageProgress(Player player, float partial) {
        State s = STATES.computeIfAbsent(player.getUUID(), k -> new State());
        return s.phase == Phase.PAGE_SWEEP ? Math.min(1f, (s.timer + partial) / 9f) : (s.phase == Phase.READY ? 1f : 0f);
    }
    public static void tick(Player player) {
        State s = STATES.computeIfAbsent(player.getUUID(), k -> new State());
        int slot = player.getInventory().selected;
        boolean held = isHoldingGrimoire(player);
        if (slot != s.lastSlot) {
            boolean reenter = held && s.lastSlot != -1;
            s.lastSlot = slot;
            if (reenter) { s.phase = Phase.PAGE_SWEEP; s.timer = 0; selectorOpen = false; }
            else if (!held) { s.phase = Phase.HIDDEN; selectorOpen = false; }
            else if (s.phase == Phase.HIDDEN) s.phase = Phase.READY;
        }
        if (!held) { s.phase = Phase.HIDDEN; selectorOpen = false; }
        else if (s.phase == Phase.PAGE_SWEEP && ++s.timer >= 9) s.phase = Phase.READY;
    }
    public static void toggleSelector() {
        selectorOpen = !selectorOpen; selectedNode = -1;
    }
    public static boolean selectorOpen() { return selectorOpen; }
    public static int selectedNode() { return selectedNode; }
    public static void selectNode(int node) { selectedNode = node; }
    public static void markFloatingRender(UUID player) {}
    private GrimoireClientState() {}
}
