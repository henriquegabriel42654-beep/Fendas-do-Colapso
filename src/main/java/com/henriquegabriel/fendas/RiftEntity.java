package com.henriquegabriel.fendas;

import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

public class RiftEntity extends Entity {
    private static final int EMERGE_TICKS = 80; // 4 segundos

    private enum State { WAITING, EMERGING, FIGHTING }

    private State state = State.WAITING;
    private String bossId = "minecraft:zombie";
    private UUID bossUuid;
    private int radius = 16;
    private int progress;

    public RiftEntity(EntityType<? extends RiftEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(String bossId, int radius) {
        this.bossId = bossId;
        this.radius = radius;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;

        if (tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.2, getZ(), 30, 0.15, 0.9, 0.15, 0.02);
        }
        if (tickCount % 100 == 0) play(level, SoundEvents.PORTAL_AMBIENT, 0.6F, 0.6F);

        switch (state) {
            case WAITING -> {
                if (tickCount % 10 == 0 && level.getNearestPlayer(getX(), getY(), getZ(), radius,
                        EntitySelector.NO_SPECTATORS) != null) {
                    summonBoss(level);
                }
            }
            case EMERGING -> emerge(level);
            case FIGHTING -> {
                Entity boss = level.getEntity(bossUuid);
                if (boss != null && !boss.isAlive()) close(level);
            }
        }
    }

    private void summonBoss(ServerLevel level) {
        Entity entity = EntityType.byString(bossId).map(type -> type.create(level)).orElse(null);
        if (!(entity instanceof Mob boss)) {
            discard();
            return;
        }
        boss.moveTo(getX(), getY() - boss.getBbHeight(), getZ(), getYRot(), 0.0F);
        EventHooks.finalizeMobSpawn(boss, level, level.getCurrentDifficultyAt(blockPosition()), MobSpawnType.EVENT, null);
        boss.setNoAi(true);
        boss.setInvulnerable(true);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);

        bossUuid = boss.getUUID();
        progress = 0;
        state = State.EMERGING;
        play(level, SoundEvents.END_PORTAL_SPAWN, 1.0F, 0.8F);
    }

    private void emerge(ServerLevel level) {
        if (!(level.getEntity(bossUuid) instanceof Mob boss)) return; // ainda carregando

        progress++;
        double depth = boss.getBbHeight() * (1.0 - (double) progress / EMERGE_TICKS);
        boss.setPos(getX(), getY() - depth, getZ());
        level.sendParticles(ParticleTypes.DRAGON_BREATH, getX(), getY() + 0.2, getZ(), 6, 1.0, 0.1, 1.0, 0.01);

        if (progress >= EMERGE_TICKS) {
            boss.setPos(getX(), getY(), getZ());
            boss.setNoAi(false);
            boss.setInvulnerable(false);
            state = State.FIGHTING;
        }
    }

    private void close(ServerLevel level) {
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0, getZ(), 80, 0.3, 1.0, 0.3, 0.15);
        play(level, SoundEvents.BEACON_DEACTIVATE, 1.0F, 0.8F);
        discard();
    }

    private void play(ServerLevel level, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, blockPosition(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("State", state.name());
        tag.putString("Boss", bossId);
        tag.putInt("Radius", radius);
        tag.putInt("Progress", progress);
        if (bossUuid != null) tag.putUUID("BossUUID", bossUuid);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Boss")) bossId = tag.getString("Boss");
        if (tag.contains("Radius")) radius = tag.getInt("Radius");
        progress = tag.getInt("Progress");
        if (tag.hasUUID("BossUUID")) {
            bossUuid = tag.getUUID("BossUUID");
            state = State.valueOf(tag.getString("State"));
        }
    }
}
