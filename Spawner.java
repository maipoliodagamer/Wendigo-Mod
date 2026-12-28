package dev.hollow;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

/** Own spawner, so it works in every biome and dimension, day or night. */
public final class Spawner {
    private static final double MIN_DISTANCE = 24;

    private static final Map<UUID, Long> CALM_UNTIL = new HashMap<>();

    /** 3 to 5 quiet minutes for this player. */
    static void calm(ServerPlayer player) {
        long now = player.server.overworld().getGameTime();
        CALM_UNTIL.put(player.getUUID(), now + Config.calmMinMinutes * 1200L
                + player.getRandom().nextInt((Config.calmMaxMinutes - Config.calmMinMinutes) * 1200 + 1));
    }

    static boolean isCalm(LivingEntity entity) {
        return entity instanceof ServerPlayer player
                && CALM_UNTIL.getOrDefault(player.getUUID(), 0L) > player.server.overworld().getGameTime();
    }

    static void reset() { CALM_UNTIL.clear(); }

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % (Config.spawnIntervalSeconds * 20L) != 0 || level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator() || isCalm(player)) continue;
            if (level.getEntitiesOfClass(Wendigo.class,
                    player.getBoundingBox().inflate(96)).size() >= Config.maxPerPlayer) continue;
            trySpawn(level, player);
        }
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;
        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = 26 + random.nextDouble() * 22;
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * radius);
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, player.getBlockY() + 16, z);
            if (!level.hasChunkAt(pos)) continue;
            for (; pos.getY() > player.getBlockY() - 16; pos.move(Direction.DOWN)) {
                BlockPos below = pos.below();
                if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) continue;
                AABB box = HollowMod.WENDIGO.getDimensions()
                        .makeBoundingBox(x + 0.5, pos.getY(), z + 0.5);
                if (!level.noCollision(box) || level.containsAnyLiquid(box)
                        || level.hasNearbyAlivePlayer(x + 0.5, pos.getY(), z + 0.5, MIN_DISTANCE)) continue;
                Wendigo wendigo = HollowMod.WENDIGO.create(level);
                if (wendigo == null) return;
                wendigo.moveTo(x + 0.5, pos.getY(), z + 0.5, random.nextFloat() * 360, 0);
                wendigo.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
                level.addFreshEntity(wendigo);
                return;
            }
        }
    }
}
