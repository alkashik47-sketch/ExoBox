package com.example.examplemod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ExampleMod.MODID);

    public static final RegistryObject<EntityType<ExoBoxEntity>> EXO_BOX =
            ENTITY_TYPES.register("exo_box",
                    () -> EntityType.Builder.<ExoBoxEntity>of(ExoBoxEntity::new, MobCategory.MISC)
                            .sized(1.5f, 1.5f)
                            .clientTrackingRange(10)
                            .setUpdateInterval(1)
                            .build("exo_box"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}