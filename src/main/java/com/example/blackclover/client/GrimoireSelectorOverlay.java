package com.example.blackclover.client;

import com.example.blackclover.client.state.GrimoireClientState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Lightweight holographic radial selector overlay. Eight reserve nodes only: no spell logic exists here.
 * For production replace line primitives with a shader-backed rune atlas and SDF glow pass.
 */
public final class GrimoireSelectorOverlay {
    private static final int NODES = 8;
    public static void render(GuiGraphics g, int width, int height, float partialTick) {
        int cx = width / 2, cy = height / 2;
        float time = (System.currentTimeMillis() % 100000L) / 1000f;
        g.fill(0, 0, width, height, 0x42050918);
        // Rotating runic rings are approximated by segmented cyan/violet arcs.
        ring(g, cx, cy, 76, 0xFF8B4DFF, time * 34f, 72);
        ring(g, cx, cy, 91, 0xFF42DFFF, -time * 21f, 96);
        ring(g, cx, cy, 108, 0x88F4C8FF, time * 12f, 120);
        g.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font,
            Component.literal("GRIMOIRE • MANA"), cx, cy - 8, 0xFFE8F7FF);
        g.fill(cx - 43, cy + 8, cx + 43, cy + 13, 0xAA17243D);
        g.fill(cx - 41, cy + 9, cx + 18, cy + 12, 0xFF55DFFF); // placeholder mana meter
        for (int i=0;i<NODES;i++) {
            double a = (Math.PI * 2 * i / NODES) - Math.PI/2 + time * .08;
            int nx = cx + (int)(Math.cos(a) * 91);
            int ny = cy + (int)(Math.sin(a) * 91);
            int color = (GrimoireClientState.selectedNode() == i) ? 0xFFFFD778 : 0xFF75DFFF;
            g.fill(nx-7, ny-7, nx+8, ny+8, 0xAA10172B);
            g.fill(nx-4, ny-4, nx+5, ny+5, color);
            g.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font,
                Component.literal("·"), nx, ny-4, 0xFFFFFFFF);
        }
        g.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font,
            Component.literal("NODOS RESERVADOS — SIN HECHIZOS"), cx, cy + 123, 0xFFB9C8E8);
    }
    private static void ring(GuiGraphics g,int cx,int cy,int radius,int color,float rotation,int segments) {
        for (int i=0;i<segments;i++) {
            double a1=Math.toRadians(i*360.0/segments+rotation);
            double a2=Math.toRadians((i+0.72)*360.0/segments+rotation);
            int x1=cx+(int)(Math.cos(a1)*radius), y1=cy+(int)(Math.sin(a1)*radius);
            int x2=cx+(int)(Math.cos(a2)*radius), y2=cy+(int)(Math.sin(a2)*radius);
            // Short glowing dash; avoids expensive immediate-mode GL line state.
            g.fill(Math.min(x1,x2),Math.min(y1,y2),Math.max(x1,x2)+1,Math.max(y1,y2)+1,color);
        }
    }
    private GrimoireSelectorOverlay() {}
}
