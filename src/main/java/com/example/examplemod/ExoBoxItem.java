package com.example.examplemod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class ExoBoxItem extends Item {

    public ExoBoxItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && !toggleVehicle(player)) {
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /**
     * Shared activation path for right click and the Curios key.
     * Only the logical server may summon or dismiss a chair.
     */
    boolean toggleVehicle(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)
                || !player.isAlive() || player.isSpectator()
                || player.getCooldowns().isOnCooldown(this)) {
            return false;
        }

        if (player.getPersistentData().hasUUID("ExoBoxUUID")) {
            UUID boxUUID = player.getPersistentData().getUUID("ExoBoxUUID");
            Entity entity = serverLevel.getEntity(boxUUID);

            if (entity instanceof ExoBoxEntity exoBox) {
                if (!exoBox.retract()) {
                    return false;
                }
                player.getCooldowns().addCooldown(this, ExoBoxEntity.ASSEMBLY_TICKS);
            }
            // Preserve the original UUID handling for missing entities.
            player.getPersistentData().remove("ExoBoxUUID");
            return true;
        }

        // Do not spawn a second vehicle while riding another one.
        if (player.isPassenger()) {
            return false;
        }

        ExoBoxEntity exoBox = ModEntities.EXO_BOX.get().create(serverLevel);
        if (exoBox == null) {
            return false;
        }
        exoBox.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        exoBox.beginAssembly();
        if (!serverLevel.addFreshEntity(exoBox)) {
            return false;
        }

        if (!player.startRiding(exoBox)) {
            // Failed boarding must not leave an extra chair behind.
            exoBox.discard();
            return false;
        }

        serverLevel.playSound(null, exoBox.getX(), exoBox.getY(), exoBox.getZ(),
                NanoSounds.OPEN, SoundSource.PLAYERS, 0.65F, 1.0F);
        player.getCooldowns().addCooldown(this, ExoBoxEntity.ASSEMBLY_TICKS);
        player.getPersistentData().putUUID("ExoBoxUUID", exoBox.getUUID());
        return true;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(
                Component.translatable("tooltip.exobox.exo_box.line1")
                        .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
                Component.translatable("tooltip.exobox.exo_box.line2")
                        .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
                Component.translatable("tooltip.exobox.exo_box.flavor")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC)
        );
        tooltip.add(
                Component.literal("Calamity reference")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
        );

    }
}