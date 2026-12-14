package com.forgottenforest.entity;

import com.forgottenforest.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Наблюдатель. Стоит между деревьями и смотрит на игрока.
 * Если на него смотреть слишком долго или ударить — перемещается за другие деревья.
 * Не атакует и не умирает.
 */
public class Watcher extends Monster {
    private static final double SEARCH_RANGE = 64.0;
    private static final int LOOK_THRESHOLD = 40;   // тиков взгляда, после которых он прячется
    private static final int IDLE_LIMIT = 200;      // тиков без игроков рядом -> исчезает

    private int lookedAtTicks = 0;
    private int idleTicks = 0;

    public Watcher(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setSilent(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.getLevel();
        if (level.isClientSide) return;

        Player nearest = level.getNearestPlayer(this, SEARCH_RANGE);
        if (nearest == null) {
            if (++idleTicks > IDLE_LIMIT) this.discard();
            return;
        }
        idleTicks = 0;

        this.lookAt(EntityAnchorArgument.Anchor.EYES, nearest.getEyePosition());

        if (isLookingAt(nearest, this, level)) {
            if (++lookedAtTicks > LOOK_THRESHOLD) {
                lookedAtTicks = 0;
                relocate();
            }
        } else {
            lookedAtTicks = 0;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.getLevel().isClientSide) relocate();
        return false;
    }

    /** Перемещается примерно в 20–32 блоках от игрока, у дерева. Если места нет — остаётся на месте. */
    private void relocate() {
        if (!(this.getLevel() instanceof ServerLevel server)) return;
        Player player = server.getNearestPlayer(this, SEARCH_RANGE);
        if (player == null) return;

        for (int i = 0; i < 25; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2;
            double dist = 20 + this.random.nextDouble() * 12;
            int x = Mth.floor(player.getX() + Math.cos(angle) * dist);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * dist);
            int y = server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (hasTreeNearby(server, new BlockPos(x, y, z))) {
                server.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1, this.getZ(), 25, 0.3, 0.8, 0.3, 0.1);
                this.moveTo(x + 0.5, y, z + 0.5, this.getYRot(), this.getXRot());
                server.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.6F, 0.5F);
                return;
            }
        }
    }

    /** Смотрит ли игрок на цель и нет ли между ними блоков (за деревом его не видно). */
    public static boolean isLookingAt(Player player, Entity target, Level level) {
        Vec3 look = player.getViewVector(1.0F).normalize();
        Vec3 toTarget = target.getEyePosition().subtract(player.getEyePosition()).normalize();
        if (look.dot(toTarget) < 0.96) return false;

        HitResult hit = level.clip(new ClipContext(
                player.getEyePosition(), target.getEyePosition(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS;
    }

    public static boolean hasTreeNearby(Level level, BlockPos center) {
        return BlockPos.betweenClosedStream(center.offset(-3, -1, -3), center.offset(3, 5, 3))
                .anyMatch(p -> level.getBlockState(p).is(BlockTags.LOGS));
    }

    /** Вызывается, когда игрок срубил достаточно брёвен. Не спавнит второго, если уже есть один рядом. */
    public static void trySummon(ServerLevel level, Player player) {
        if (!level.getEntitiesOfClass(Watcher.class, player.getBoundingBox().inflate(128)).isEmpty()) return;

        for (int i = 0; i < 30; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2;
            double dist = 18 + level.random.nextDouble() * 10;
            int x = Mth.floor(player.getX() + Math.cos(angle) * dist);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!hasTreeNearby(level, new BlockPos(x, y, z))) continue;

            Watcher watcher = ModEntities.WATCHER.get().create(level);
            if (watcher == null) return;
            watcher.moveTo(x + 0.5, y, z + 0.5, level.random.nextFloat() * 360F, 0F);
            level.addFreshEntity(watcher);

            player.displayClientMessage(
                    Component.translatable("message.forgottenforest.watcher")
                            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC),
                    true);
            return;
        }
    }
}
