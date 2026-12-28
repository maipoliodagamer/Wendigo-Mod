package dev.hollow;

import java.util.EnumSet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Stalks from a distance, freezes when watched, then charges. */
public class Wendigo extends Monster {
    private static final EntityDataAccessor<Boolean> HUNTING =
            SynchedEntityData.defineId(Wendigo.class, EntityDataSerializers.BOOLEAN);
    private boolean enraged;
    private int stalkTicks;
    private int beatCooldown;
    private boolean crippleReady = true;
    private ServerPlayer chased;
    private int chaseTicks;
    private Vec3 lastPrint = Vec3.ZERO;
    private boolean leftFoot;
    private final Haunting haunting = new Haunting(this);

    public Wendigo(EntityType<? extends Wendigo> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HUNTING, false);
    }

    /** True while chasing. Synced so the client can draw fog. */
    public boolean isHunting() { return entityData.get(HUNTING); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300)
                .add(Attributes.ATTACK_DAMAGE, 18)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 96)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.SAFE_FALL_DISTANCE, 16);
    }

    @Override
    protected void registerGoals() {
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreakDoorGoal(this, 60, difficulty -> true) {
            @Override protected int getDoorBreakTime() { return 60; } // vanilla minimum is 240
        });
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.5f) {
            @Override public boolean canUse() { return enraged && super.canUse(); }
        });
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.4, true) {
            @Override public boolean canUse() { return enraged && super.canUse(); }
            @Override public boolean canContinueToUse() { return enraged && super.canContinueToUse(); }
        });
        goalSelector.addGoal(4, new StalkGoal());
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        // false: finds players through walls, no need to be seen or provoked
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                prey -> (prey instanceof Animal || prey instanceof AbstractVillager)
                        && getHealth() < getMaxHealth() * 0.7f && distanceToSqr(prey) < 144));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                player -> !Spawner.isCalm(player)));
    }

    @Override
    public boolean removeWhenFarAway(double distanceSquared) {
        return distanceSquared > 128 * 128;
    }

    private void enrage() {
        if (!enraged) {
            enraged = true;
            crippleReady = true;
            playSound(SoundEvents.RAVAGER_ROAR, 2.0f, 0.6f);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hit = super.hurt(source, amount);
        if (hit && source.getEntity() instanceof Player player) {
            if (!player.isCreative()) setTarget(player);
            enrage();
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (tickCount % 20 == 0) heal(2);
        leaveTracks();
        LivingEntity target = getTarget();
        if (enraged && target instanceof ServerPlayer player && chased == null) {
            chased = player;
            chaseTicks = 0;
        }
        // False safety: escaped, died, or survived a minute, so it goes away for a while
        if (chased != null && (++chaseTicks > Config.chaseSeconds * 20 || !chased.isAlive()
                || chased.level() != level() || distanceToSqr(chased) > 40 * 40)) {
            Spawner.calm(chased);
            chased = null;
            retreat();
        }
        // Lost the chase: go back to stalking
        if (target == null || distanceToSqr(target) > 40 * 40) enraged = false;
        if (target == null) stalkTicks = 0;
        if (target instanceof ServerPlayer player) haunt(player);
        if (enraged && target instanceof Player) {
            if (tickCount % 50 == 0) playSound(SoundEvents.RAVAGER_ROAR, 3.0f, 0.6f);
        } else if (random.nextInt(200) == 0 && level().getNearestPlayer(this, 40) != null) {
            mimic();
        }
        entityData.set(HUNTING, enraged);
        if (tickCount % 20 == 0 && level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) snuffTorches();
    }

    /** Drops the hunt but stays in the world. */
    private void retreat() {
        targetSelector.getAvailableGoals().forEach(goal -> goal.stop());
        setTarget(null);
        enraged = false;
        stalkTicks = 0;
        getNavigation().stop();
    }

    @Override
    public void die(DamageSource source) {
        if (chased != null) Spawner.calm(chased);
        super.die(source);
    }

    /** Hoofprints in snow, alternating left and right. */
    private void leaveTracks() {
        if (!onGround() || position().distanceToSqr(lastPrint) < 1.4) return;
        BlockState feet = level().getBlockState(blockPosition());
        double y;
        if (feet.is(Blocks.SNOW)) {
            y = blockPosition().getY() + feet.getValue(SnowLayerBlock.LAYERS) * 0.125 + 0.01;
        } else if (level().getBlockState(getOnPos()).is(Blocks.SNOW_BLOCK)) {
            y = getY() + 0.01;
        } else {
            return;
        }
        lastPrint = position();
        leftFoot = !leftFoot;
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        double side = leftFoot ? 0.25 : -0.25;
        ServerLevel server = (ServerLevel) level();
        for (ServerPlayer viewer : server.players()) {
            // count 0 passes the facing angle to the client as the x "speed"
            server.sendParticles(viewer, HollowMod.HOOFPRINT, true,
                    getX() + Math.cos(yaw) * side, y, getZ() + Math.sin(yaw) * side,
                    0, -yaw, 0, 0, 1);
        }
    }

    /** Heartbeat, darkness and mimicry, aimed at the player being hunted. */
    private void haunt(ServerPlayer player) {
        double distance = distanceTo(player);
        if (distance < 32 && --beatCooldown <= 0) {
            beatCooldown = Mth.clamp((int) distance, 8, 32);
            player.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0f, 1.0f);
        }
        if (distance < 16 && tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false), this);
        }
    }

    /** Copies an animal, or now and then a person, to draw players in. */
    private void mimic() {
        SoundEvent[] voices = {SoundEvents.COW_AMBIENT, SoundEvents.PIG_AMBIENT, SoundEvents.SHEEP_AMBIENT,
                SoundEvents.CHICKEN_AMBIENT, SoundEvents.WOLF_HOWL, SoundEvents.FOX_SCREECH,
                SoundEvents.VILLAGER_AMBIENT, SoundEvents.PLAYER_HURT};
        playSound(voices[random.nextInt(voices.length)], 1.5f, 0.85f);
    }

    private void snuffTorches() {
        for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-5, -2, -5), blockPosition().offset(5, 4, 5))) {
            BlockState state = level().getBlockState(pos);
            if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)
                    || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH)) {
                level().destroyBlock(pos, true, this);
            }
        }
    }

    /** Reappears 24-30 blocks behind the target. */
    void vanishBehind(LivingEntity target) {
        Vec3 look = target.getViewVector(1).multiply(1, 0, 1).normalize();
        for (int attempt = 0; attempt < 8; attempt++) {
            double back = 24 + random.nextDouble() * 6;
            double x = target.getX() - look.x * back + random.nextInt(5) - 2;
            double z = target.getZ() - look.z * back + random.nextInt(5) - 2;
            if (randomTeleport(x, target.getY() + 8, z, false)) {
                getNavigation().stop();
                return;
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData data) {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Config.health);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Config.damage);
        setHealth(getMaxHealth());
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    // Climbing
    @Override protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }
    @Override public boolean onClimbable() { return horizontalCollision; }

    @Override
    public boolean doHurtTarget(Entity victim) {
        boolean hit = super.doHurtTarget(victim);
        if (hit && crippleReady && victim instanceof LivingEntity living) {
            crippleReady = false;
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80), this);
        }
        return hit;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        if (victim instanceof Player || victim instanceof Animal || victim instanceof AbstractVillager) heal(80);
        return super.killedEntity(level, victim);
    }

    private boolean watchedBy(LivingEntity viewer) {
        Vec3 toMe = getEyePosition().subtract(viewer.getEyePosition()).normalize();
        return viewer.getViewVector(1).dot(toMe) > 0.5 && viewer.hasLineOfSight(this);
    }

    @Override protected SoundEvent getAmbientSound() { return null; } // silent while stalking
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.5f; }

    /** Watches from cover. Hunts if stared at for 30 seconds, chased, or (rarely) as an ambush. */
    private class StalkGoal extends Goal {
        private int seenTicks, seenStreak, chasedTicks;
        private double lastDistance;

        StalkGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() { return !enraged; }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target != null && !(target instanceof Player)) {
                enrage(); // animals and villagers are just food
                return;
            }
            if (!((target != null ? target : level().getNearestPlayer(Wendigo.this, 128))
                    instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()) return;
            double distance = distanceTo(player);
            boolean seen = watchedBy(player);
            seenStreak = seen ? seenStreak + 1 : 0;
            getLookControl().setLookAt(player, 30, 30);

            if (!player.isCreative() && !Spawner.isCalm(player)) {
                if (seen) seenTicks++;
                else if (seenTicks > 0 && tickCount % 4 == 0) seenTicks--;
                boolean closingIn = seen && distance < 20 && distance < lastDistance - 0.05;
                chasedTicks = closingIn ? chasedTicks + 1 : Math.max(0, chasedTicks - 1);
                boolean ambush = ++stalkTicks > 2400 && !seen && distance < 14;
                if (seenTicks >= 600 || chasedTicks > 30 || (seen && distance < 6) || ambush) {
                    seenTicks = chasedTicks = stalkTicks = 0;
                    setTarget(player);
                    enrage();
                    return;
                }
            }
            lastDistance = distance;

            if (distance > 72) {
                if (tickCount % 40 == 0) vanishBehind(player);
                return;
            }
            if (Haunting.indoorsAtNight(player) && distance < 40 && !Spawner.isCalm(player)) {
                haunting.tick(player, seenStreak);
                return;
            }
            if (seen && seenStreak < 12) {
                getNavigation().stop(); // freeze and stare before slipping away
                return;
            }
            if (tickCount % 10 != 0) return;
            boolean goodSpot = hiddenFrom(player, position()) && distance > 8 && distance < 32;
            if (goodSpot) {
                getNavigation().stop();
                return;
            }
            if (!seen && !getNavigation().isDone()) return; // finish the move
            Vec3 cover = findCover(player);
            if (cover != null) {
                getNavigation().moveTo(cover.x, cover.y, cover.z, seen ? 1.35 : 1.0);
            } else if (distance < 20) {
                Vec3 away = DefaultRandomPos.getPosAway(Wendigo.this, 16, 7, player.position());
                if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.0);
            } else if (distance > 36) {
                getNavigation().moveTo(player, 0.9);
            }
        }
    }

    /** True if blocks hide both the head and chest of a wendigo standing at feet. */
    private boolean hiddenFrom(Player player, Vec3 feet) {
        for (double height : new double[] {1.2, 2.6}) {
            ClipContext ray = new ClipContext(player.getEyePosition(), feet.add(0, height, 0),
                    ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this);
            if (level().clip(ray).getType() == HitResult.Type.MISS) return false;
        }
        return true;
    }

    /** Looks for trunks, walls and ledges, and picks a spot on the far side from the player. */
    private Vec3 findCover(Player player) {
        Vec3 best = null;
        double bestScore = -1.0e9;
        Vec3 look = player.getViewVector(1).multiply(1, 0, 1).normalize();
        BlockPos center = player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -26; dx <= 26; dx++) {
            for (int dz = -26; dz <= 26; dz++) {
                if (dx * dx + dz * dz < 81 || !level().hasChunkAt(center.offset(dx, 0, dz))) continue;
                Direction away = Direction.getNearest(dx, 0, dz);
                for (int dy = -5; dy <= 6; dy++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level().getBlockState(pos).blocksMotion()
                            || !level().getBlockState(pos.above()).blocksMotion()) continue;
                    BlockPos feet = pos.relative(away);
                    if (!level().getBlockState(feet.below()).isFaceSturdy(level(), feet.below(), Direction.UP)) continue;
                    Vec3 spot = Vec3.atBottomCenterOf(feet);
                    double behind = -look.dot(spot.subtract(player.position()).normalize());
                    double score = behind * 8 - Math.sqrt(distanceToSqr(spot));
                    if (score <= bestScore) continue;
                    var box = getDimensions(getPose()).makeBoundingBox(spot);
                    if (level().noCollision(box) && !level().containsAnyLiquid(box) && hiddenFrom(player, spot)) {
                        bestScore = score;
                        best = spot;
                    }
                }
            }
        }
        return best;
    }
}
