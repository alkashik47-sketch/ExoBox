package com.example.examplemod.client;

import com.example.examplemod.ExoBoxEntity;
import com.example.examplemod.ExoBoxNetwork;

import net.minecraft.client.Minecraft;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

@Mod.EventBusSubscriber(
        modid = "exobox",
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class ExoBoxClientEvents {

    private static boolean vehicleKeyHeld;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {

        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        // Забираем нажатие переключения скорости
        boolean toggleSpeed =
                ExoBoxKeyMappings.TOGGLE_SPEED.consumeClick();

        // Drain queued clicks even in menus and while outside a world.
        // Ignore keyboard autorepeat until the key is released.
        if (ModList.get().isLoaded("curios")) {
            boolean clicked = false;
            while (ExoBoxKeyMappings.TOGGLE_EXO_BOX.consumeClick()) {
                clicked = true;
            }
            boolean firstPress = clicked && !vehicleKeyHeld;
            vehicleKeyHeld = ExoBoxKeyMappings.TOGGLE_EXO_BOX.isDown();

            if (firstPress && minecraft.player != null
                    && minecraft.screen == null && !minecraft.player.isSpectator()) {
                ExoBoxNetwork.sendCuriosToggleToServer();
            }
        }

        if (minecraft.player == null) {
            return;
        }

        if (!(minecraft.player.getVehicle() instanceof ExoBoxEntity exoBox)) {
            return;
        }

        // Не принимаем игровые нажатия, пока открыто меню
        boolean controlsEnabled = minecraft.screen == null;

        boolean forward = controlsEnabled && minecraft.options.keyUp.isDown();
        boolean backward = controlsEnabled && minecraft.options.keyDown.isDown();
        boolean left = controlsEnabled && minecraft.options.keyLeft.isDown();
        boolean right = controlsEnabled && minecraft.options.keyRight.isDown();

        boolean ascend = controlsEnabled && minecraft.options.keyJump.isDown();
        boolean descend = controlsEnabled && ExoBoxKeyMappings.DESCEND.isDown();
        // Немедленно обновляем управление на клиенте
        exoBox.setFlightInput(
                forward,
                backward,
                left,
                right,
                ascend,
                descend
        );

// Локально переключаем скорость
        if (controlsEnabled && toggleSpeed) {
            exoBox.toggleFlightSpeed();

            Component mode = switch (exoBox.getSpeedMode()) {
                case 0 -> Component.translatable("message.exobox.speed.precision")
                        .withStyle(ChatFormatting.AQUA);
                case 2 -> Component.translatable("message.exobox.speed.fast")
                        .withStyle(ChatFormatting.LIGHT_PURPLE);
                default -> Component.translatable("message.exobox.speed.normal")
                        .withStyle(ChatFormatting.GREEN);
            };

            minecraft.player.displayClientMessage(
                    Component.translatable("message.exobox.flight_mode", mode),
                    true
            );
        }

        ExoBoxNetwork.sendToServer(
                new ExoBoxNetwork.FlightInputPacket(
                        forward,
                        backward,
                        left,
                        right,
                        ascend,
                        descend,
                        controlsEnabled && toggleSpeed

                )
        );
    }
}