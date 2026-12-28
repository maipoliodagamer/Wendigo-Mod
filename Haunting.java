package dev.hollow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Window watching and knocking, while the player is under a roof at night. */
final class Haunting {
    private final Wendigo wendigo;
    private Vec3 window;
    private BlockPos knockAt;
    private int searchCooldown, knockCooldown = 200, knocksLeft;

    Haunting(Wendigo wendigo) { this.wendigo = wendigo; }

    static boolean indoorsAtNight(ServerPlayer player) {
        Level level = player.level();
        return level.isNight() && level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                player.getBlockX(), player.getBlockZ()) > player.getBlockY() + 1;
    }

    void tick(ServerPlayer player, int watchedTicks) {
        knock(player);
        if (--searchCooldown <= 0) {
            searchCooldown = 100;
            window = findWindow(player);
        }
        if (window == null) {
            wendigo.getNavigation().stop();
            return;
        }
        boolean there = wendigo.position().distanceToSqr(window) < 2.5;
        if (there) {
            wendigo.getNavigation().stop();
            // Gone as soon as you come close or stare too long
            if (wendigo.distanceTo(player) < 5 || watchedTicks > 100) {
                wendigo.vanishBehind(player);
                window = null;
                searchCooldown = 400;
            }
        } else if (wendigo.tickCount % 10 == 0) {
            wendigo.getNavigation().moveTo(window.x, window.y, window.z, 0.9);
        }
    }

    private void knock(ServerPlayer player) {
        Level level = player.level();
        if (--knockCooldown > 0) return;
        if (knocksLeft == 0) {
            knockAt = findKnockSpot(player);
            knocksLeft = knockAt == null ? 0 : 3;
            if (knockAt == null) knockCooldown = 100;
            return;
        }
        level.playSound(null, knockAt, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8f, 0.7f);
        knockCooldown = --knocksLeft > 0 ? 14 : 300 + wendigo.getRandom().nextInt(400);
    }

    /** A wooden door if there is one, otherwise a wall. */
    private BlockPos findKnockSpot(ServerPlayer player) {
        BlockPos at = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-8, -1, -8), at.offset(8, 2, 8))) {
            if (DoorBlock.isWoodenDoor(player.level().getBlockState(pos))) return pos.immutable();
        }
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(wendigo.getRandom());
        for (int i = 2; i <= 8; i++) {
            BlockPos pos = at.above().relative(side, i);
            if (!player.level().getBlockState(pos).isAir()) return pos;
        }
        return null;
    }

    /** A standing spot just outside a glass block or pane. */
    private Vec3 findWindow(ServerPlayer player) {
        Level level = player.level();
        BlockPos at = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-8, 0, -8), at.offset(8, 3, 8))) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof TransparentBlock || state.getBlock() instanceof IronBarsBlock)) continue;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos out = pos.relative(side);
                if (out.distSqr(at) <= pos.distSqr(at) || out.distSqr(at) < 16) continue;
                for (int down = 0; down <= 3; down++) {
                    BlockPos feet = out.below(down);
                    if (!level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;
                    Vec3 spot = Vec3.atBottomCenterOf(feet);
                    boolean roofed = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            feet.getX(), feet.getZ()) > feet.getY() + 2;
                    if (!roofed && level.noCollision(HollowMod.WENDIGO.getDimensions()
                            .makeBoundingBox(spot.x, spot.y, spot.z))) return spot;
                    break;
                }
            }
        }
        return null;
    }
}
