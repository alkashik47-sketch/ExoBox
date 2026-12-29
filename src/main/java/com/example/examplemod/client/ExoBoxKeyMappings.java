package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;

import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
        modid = ExampleMod.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ExoBoxKeyMappings {

    public static final KeyMapping DESCEND = new KeyMapping(
            "key.exobox.descend",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "key.categories.exobox"
    );

    public static final KeyMapping TOGGLE_SPEED = new KeyMapping(
            "key.exobox.toggle_speed",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.exobox"
    );

    public static final KeyMapping TOGGLE_EXO_BOX = new KeyMapping(
            "key.exobox.toggle_vehicle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.exobox"
    );

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(DESCEND);
        event.register(TOGGLE_SPEED);
        if (ModList.get().isLoaded("curios")) {
            event.register(TOGGLE_EXO_BOX);
        }
    }
}