package com.example.examplemod;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

public class ExoPrismItem extends Item {

    public ExoPrismItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(
                Component.translatable("tooltip.exobox.exo_prism.line1")
                        .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
                Component.translatable("tooltip.exobox.exo_prism.line2")
                        .withStyle(ChatFormatting.GRAY)
        );

        tooltip.add(
                Component.translatable("tooltip.exobox.exo_prism.flavor")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC)
        );
        tooltip.add(
                Component.literal("Calamity reference")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
        );

    }
}