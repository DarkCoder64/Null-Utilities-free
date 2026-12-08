package com.example.nullmod;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * Right-click: builds 8 nether portals in a ring around the user and
 * 50 "Null Soldiers" come out of them.
 */
public class NullFishingRodItem extends Item {
    private static final int PORTALS = 8;
    private static final int SOLDIERS = 50;
    private static final int RADIUS = 7;            // distance of each portal from the player
    private static final int COOLDOWN_TICKS = 20 * 30;

    public NullFishingRodItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (world instanceof ServerWorld sw) {
            summon(sw, user);
            user.getItemCooldownManager().set(user.getStackInHand(hand), COOLDOWN_TICKS);
        }
        return ActionResult.SUCCESS;
    }

    private static void summon(ServerWorld world, PlayerEntity user) {
        BlockPos origin = user.getBlockPos();
        int perPortal = SOLDIERS / PORTALS;     // 6
        int extra = SOLDIERS % PORTALS;         // first 2 portals get 7 -> total exactly 50

        for (int i = 0; i < PORTALS; i++) {
            double ang = i * (Math.PI * 2 / PORTALS);
            int cx = origin.getX() + (int) Math.round(Math.cos(ang) * RADIUS);
            int cz = origin.getZ() + (int) Math.round(Math.sin(ang) * RADIUS);

            // Portal plane faces the player
            boolean radialIsX = Math.abs(cx - origin.getX()) >= Math.abs(cz - origin.getZ());
            Direction.Axis axis = radialIsX ? Direction.Axis.Z : Direction.Axis.X;

            BlockPos base = new BlockPos(cx, origin.getY() - 1, cz);
            buildPortal(world, base, axis);

            // portal centre (x/z); soldiers appear ~1.5 blocks in front, toward the player
            double px = axis == Direction.Axis.X ? base.getX() + 1.0 : base.getX() + 0.5;
            double pz = axis == Direction.Axis.Z ? base.getZ() + 1.0 : base.getZ() + 0.5;
            double dx = user.getX() - px, dz = user.getZ() - pz;
            double len = Math.max(0.001, Math.sqrt(dx * dx + dz * dz));
            double sx = px + dx / len * 1.5, sz = pz + dz / len * 1.5;

            int count = perPortal + (i < extra ? 1 : 0);
            for (int n = 0; n < count; n++) {
                double ox = (world.getRandom().nextDouble() - 0.5) * 2.0;
                double oz = (world.getRandom().nextDouble() - 0.5) * 2.0;
                spawnSoldier(world, sx + ox, origin.getY(), sz + oz);
            }
        }
        world.playSound(null, origin, SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.PLAYERS, 1.0f, 0.6f);
    }

    /** 4 wide x 5 tall obsidian frame with portal blocks inside. base = bottom corner. */
    private static void buildPortal(ServerWorld world, BlockPos base, Direction.Axis axis) {
        for (int w = 0; w <= 3; w++) {
            for (int h = 0; h <= 4; h++) {
                BlockPos p = axis == Direction.Axis.X ? base.add(w, h, 0) : base.add(0, h, w);
                boolean frame = w == 0 || w == 3 || h == 0 || h == 4;
                var state = frame
                        ? Blocks.OBSIDIAN.getDefaultState()
                        : Blocks.NETHER_PORTAL.getDefaultState().with(NetherPortalBlock.AXIS, axis);
                // NOTIFY_LISTENERS only (no neighbour updates) so portal blocks don't pop off mid-build
                world.setBlockState(p, state, Block.NOTIFY_LISTENERS);
            }
        }
    }

    private static void spawnSoldier(ServerWorld world, double x, double y, double z) {
        ZombieEntity soldier = new ZombieEntity(world);
        soldier.setPosition(x, y, z);
        soldier.setYaw(world.getRandom().nextFloat() * 360f);
        soldier.setCustomName(Text.literal("Null Soldier").formatted(Formatting.DARK_PURPLE));
        soldier.setCustomNameVisible(true);
        soldier.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));   // also stops daylight burning
        soldier.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        soldier.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        soldier.setEquipmentDropChance(EquipmentSlot.HEAD, 0f);
        soldier.setEquipmentDropChance(EquipmentSlot.CHEST, 0f);
        soldier.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
        soldier.setPersistent();
        world.spawnEntity(soldier);
    }
}
