package com.example.blackclover.item;

import com.example.blackclover.client.render.GrimoireItemRenderer;
import com.example.blackclover.grimoire.GrimoireTier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

public class GrimoireItem extends Item {
    private final GrimoireTier tier;
    public GrimoireItem(GrimoireTier tier, Properties properties) {
        super(properties); this.tier = tier;
    }
    public GrimoireTier tier() { return tier; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return GrimoireItemRenderer.INSTANCE;
            }
        });
    }
}
