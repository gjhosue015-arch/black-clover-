package com.example.blackclover.client;

import com.example.blackclover.BlackClover;
import com.example.blackclover.client.render.GrimoireItemRenderer;
import com.example.blackclover.client.state.GrimoireClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = BlackClover.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
class ClientModEvents {
    static final KeyMapping OPEN_GRIMOIRE = new KeyMapping(
        "key.blackclover.open_grimoire", GLFW.GLFW_KEY_R, "key.categories.blackclover");
    @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_GRIMOIRE);
    }
}

@Mod.EventBusSubscriber(modid = BlackClover.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GrimoireClientState.tick(mc.player);
        while (ClientModEvents.OPEN_GRIMOIRE.consumeClick()) {
            if (GrimoireClientState.isHoldingGrimoire(mc.player)) GrimoireClientState.toggleSelector();
        }
    }

    @SubscribeEvent public static void renderPlayer(RenderPlayerEvent.Pre event) {
        // The normal held-item pose is hidden only for grimoires; RenderPlayerEvent.Post draws the floating book.
        if (GrimoireClientState.isGrimoire(event.getEntity().getMainHandItem())) {
            GrimoireClientState.markFloatingRender(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent public static void renderPlayerPost(RenderPlayerEvent.Post event) {
        ItemStack stack = event.getEntity().getMainHandItem();
        if (GrimoireClientState.isGrimoire(stack)) {
            GrimoireItemRenderer.renderFloating(event.getPoseStack(), event.getMultiBufferSource(),
                event.getPackedLight(), stack, event.getEntity(), event.getPartialTick());
        }
    }

    @SubscribeEvent public static void renderHud(RenderGuiOverlayEvent.Post event) {
        if (GrimoireClientState.selectorOpen()) {
            GrimoireSelectorOverlay.render(event.getGuiGraphics(), event.getWindow().getGuiScaledWidth(),
                event.getWindow().getGuiScaledHeight(), event.getPartialTick());
        }
    }
}
