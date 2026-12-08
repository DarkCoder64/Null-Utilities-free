package com.example.nullmod;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** PLACEHOLDER power - tell me what the Totem of Null should really do. */
public class TotemOfNullItem extends Item {
    public TotemOfNullItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient()) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 20 * 30, 2));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 20 * 30, 4));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 30, 1));
            world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1f, 0.5f);
            user.getItemCooldownManager().set(user.getStackInHand(hand), 20 * 60);
        }
        return ActionResult.SUCCESS;
    }
}
