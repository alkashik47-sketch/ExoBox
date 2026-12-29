package com.example.examplemod;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ExampleMod.MODID);

    public static final RegistryObject<Item> EXO_BOX = ITEMS.register(
            "exo_box",
            () -> new ExoBoxItem(new Item.Properties().stacksTo(1))
    );
    public static final RegistryObject<Item> EXO_PRISM =
            ITEMS.register("exo_prism",
                    () -> new ExoPrismItem(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}