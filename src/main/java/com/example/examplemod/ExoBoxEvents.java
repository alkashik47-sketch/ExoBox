package com.example.examplemod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;

import java.util.UUID;

@Mod.EventBusSubscriber(
        modid = ExampleMod.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class ExoBoxEvents {

    private static final String EXO_BOX_UUID = "ExoBoxUUID";

    // Не даём пассажиру накапливать дистанцию падения
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;

        if (player.getVehicle() instanceof ExoBoxEntity) {
            player.fallDistance = 0.0F;
        }
    }

    // Отменяем урон от падения, пока игрок сидит в кресле
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player
                && player.getVehicle() instanceof ExoBoxEntity) {

            event.setCanceled(true);
            player.fallDistance = 0.0F;
        }
    }

    // Удаляем принадлежащее игроку кресло
    private static void removeExoBox(Player player) {

        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Удаляем кресло, если игрок непосредственно сидит в нём
        if (player.getVehicle() instanceof ExoBoxEntity exoBox) {
            exoBox.ejectPassengers();
            exoBox.discard();
        }

        // Ищем кресло по сохранённому UUID
        if (player.getPersistentData().hasUUID(EXO_BOX_UUID)) {

            UUID boxUUID = player.getPersistentData().getUUID(EXO_BOX_UUID);

            Entity entity = serverLevel.getEntity(boxUUID);

            if (entity instanceof ExoBoxEntity exoBox
                    && !exoBox.isRemoved()) {

                exoBox.ejectPassengers();
                exoBox.discard();
            }
        }

        // Забываем старый UUID
        player.getPersistentData().remove(EXO_BOX_UUID);
    }

    // Обработка смерти игрока
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player
                && !player.level().isClientSide) {

            removeExoBox(player);
        }
    }
    @SubscribeEvent
    public static void onDimensionChange(PlayerChangedDimensionEvent event) {

        Player player = event.getEntity();

        if (player.level().isClientSide) {
            return;
        }

        if (!player.getPersistentData().hasUUID(EXO_BOX_UUID)) {
            return;
        }

        UUID boxUUID = player.getPersistentData().getUUID(EXO_BOX_UUID);

        ServerLevel oldLevel = player.getServer().getLevel(event.getFrom());

        if (oldLevel != null) {
            Entity entity = oldLevel.getEntity(boxUUID);

            if (entity instanceof ExoBoxEntity exoBox) {
                exoBox.ejectPassengers();
                exoBox.discard();
            }
        }

        player.getPersistentData().remove(EXO_BOX_UUID);
    }
    // Дополнительная очистка при создании нового игрока после смерти
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {

        if (!event.isWasDeath()) {
            return;
        }

        removeExoBox(event.getOriginal());

        event.getEntity().getPersistentData().remove(EXO_BOX_UUID);
    }
}