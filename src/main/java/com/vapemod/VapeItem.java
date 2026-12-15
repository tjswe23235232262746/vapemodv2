package com.vapemod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class VapeItem extends Item {
    /** Set by the client entrypoint so common code never references client classes. */
    public static Runnable OPEN_GUI = () -> {};

    public VapeItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {                 // sneak + right-click = menu
            if (level.isClientSide()) OPEN_GUI.run();
            return InteractionResult.SUCCESS;
        }
        player.startUsingItem(hand);                    // hold right-click = inhale
        if (player instanceof ServerPlayer sp) Vape.start(sp);
        return InteractionResult.CONSUME;
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

    @Override public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.DRINK; }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (entity instanceof ServerPlayer sp) Vape.stop(sp);
        return true;
    }
}
