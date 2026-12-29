package com.example.examplemod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid=ExampleMod.MODID, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class NanoSounds {
    static final SoundEvent OPEN = make("assemble"), CLOSE = make("retract");
    private static SoundEvent make(String name) {
        return SoundEvent.createVariableRangeEvent(new ResourceLocation(ExampleMod.MODID, name));
    }
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.SOUND_EVENTS, helper -> {
            helper.register(OPEN.getLocation(), OPEN);
            helper.register(CLOSE.getLocation(), CLOSE);
        });
    }
}
