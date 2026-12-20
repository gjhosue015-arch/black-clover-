package com.example.blackclover.registry;

import com.example.blackclover.BlackClover;
import com.example.blackclover.item.GrimoireItem;
import com.example.blackclover.grimoire.GrimoireTier;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, BlackClover.MODID);

    public static final RegistryObject<Item> ONE = register("grimoire_one", GrimoireTier.ONE);
    public static final RegistryObject<Item> TWO = register("grimoire_two", GrimoireTier.TWO);
    public static final RegistryObject<Item> THREE = register("grimoire_three", GrimoireTier.THREE);
    public static final RegistryObject<Item> FOUR = register("grimoire_four", GrimoireTier.FOUR);
    public static final RegistryObject<Item> FIVE = register("grimoire_five", GrimoireTier.FIVE);

    private static RegistryObject<Item> register(String id, GrimoireTier tier) {
        return ITEMS.register(id, () -> new GrimoireItem(tier, new Item.Properties().stacksTo(1)));
    }
    private ModItems() {}
}
