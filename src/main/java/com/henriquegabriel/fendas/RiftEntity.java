package com.henriquegabriel.fendas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public class RiftEntity extends Entity {
    private static final int EMERGE_TICKS = 80; // 4 segundos

    private enum State { WAITING, WAVES, EMERGING, FIGHTING }

    private State state = State.WAITING;
    private RiftBar bar;
    private RiftType type = RiftType.DO_VAZIO;
    private String bossId = ""; // vazio = fenda aleatoria, sem boss
    private UUID bossUuid;
    private int radius = 16;
    private int progress;
    private long expiresAt; // 0 = nunca
    private int wave;
    private int waveTicks;
    private final List<UUID> waveMobs = new ArrayList<>();
    // bloco corrompido -> bloco original
    private final Map<BlockPos, BlockState> corrupted = new LinkedHashMap<>();

    public RiftEntity(EntityType<? extends RiftEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(RiftType type, String bossId, int radius) {
        this.type = type;
        this.bossId = bossId;
        this.radius = radius;
    }

    /** Fenda de território: tem boss. As aleatórias só têm monstros difíceis. */
    public boolean isTerritory() {
        return !bossId.isEmpty();
    }

    public RiftType getRiftType() {
        return type;
    }

    public int getRadius() {
        return radius;
    }

    public void expireAt(long gameTime) {
        this.expiresAt = gameTime;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;

        if (tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.2, getZ(), 30, 0.15, 0.9, 0.15, 0.02);
        }
        if (tickCount % 100 == 0) play(level, SoundEvents.PORTAL_AMBIENT, 0.6F, 0.6F);

        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            if (state != State.WAITING) discard();
            return;
        }
        if (tickCount % 5 == 0) spreadCorruption(level);

        switch (state) {
            case WAITING -> {
                if (expiresAt > 0 && level.getGameTime() > expiresAt) {
                    close(level);
                    return;
                }
                if (tickCount % 10 == 0 && level.getNearestPlayer(getX(), getY(), getZ(), radius,
                        EntitySelector.NO_SPECTATORS) != null) {
                    state = State.WAVES;
                    play(level, SoundEvents.END_PORTAL_SPAWN, 1.0F, 1.2F);
                }
            }
            case WAVES -> runWaves(level);
            case EMERGING -> emerge(level);
            case FIGHTING -> {
                Entity boss = level.getEntity(bossUuid);
                if (boss != null && !boss.isAlive()) {
                    reward(level, boss.position());
                    close(level);
                }
            }
        }
        if (!isRemoved()) updateBar(level);
    }

    /** Barra de vida: progresso das ondas e, depois, a vida do boss. */
    private void updateBar(ServerLevel level) {
        if (state == State.WAITING || !FendasConfig.SHOW_BAR.get()) {
            if (bar != null) {
                bar.clear();
                bar = null;
            }
            return;
        }
        if (bar == null) bar = new RiftBar(type);

        if (state == State.WAVES) {
            int total = isTerritory() ? FendasConfig.WAVES.get() : FendasConfig.RANDOM_WAVES.get();
            int size = isTerritory() ? FendasConfig.WAVE_SIZE.get() : FendasConfig.RANDOM_WAVE_SIZE.get();
            int alive = (int) waveMobs.stream().map(level::getEntity).filter(e -> e != null && e.isAlive()).count();
            int defeated = wave == 0 ? 0 : (wave - 1) * size + (waveMobs.size() - alive);
            float life = 1.0F - (float) defeated / Math.max(1, total * size);
            bar.update(level, this, Component.literal(type.color + type.displayName + " §f· Onda "
                    + Math.max(wave, 1) + "/" + total + " · " + alive + " restantes"), life);
        } else if (level.getEntity(bossUuid) instanceof LivingEntity boss) {
            bar.update(level, this, Component.literal(type.color + type.displayName + " §f· ").append(boss.getName()),
                    boss.getHealth() / Math.max(1.0F, boss.getMaxHealth()));
        }
    }

    private void runWaves(ServerLevel level) {
        waveTicks++;
        boolean cleared = waveMobs.stream().map(level::getEntity).noneMatch(e -> e != null && e.isAlive());
        int total = isTerritory() ? FendasConfig.WAVES.get() : FendasConfig.RANDOM_WAVES.get();

        if (wave >= total) {
            if (isTerritory()) {
                // próxima onda quando a atual morrer, ou depois de 60 segundos
                if (waveTicks < 40 || (!cleared && waveTicks < 1200)) return;
                waveTicks = 0;
                waveMobs.clear();
                summonBoss(level);
            } else if (waveTicks >= 40 && cleared) {
                // fenda aleatória: acaba quando a última onda morre
                reward(level, position());
                close(level);
            }
            return;
        }
        if (waveTicks < 40 || (!cleared && waveTicks < 1200)) return;

        waveTicks = 0;
        waveMobs.clear();
        wave++;
        spawnWave(level);
    }

    private void spawnWave(ServerLevel level) {
        List<? extends String> ids = isTerritory() ? FendasConfig.minions(type) : FendasConfig.elites(type);
        if (ids.isEmpty()) ids = FendasConfig.minions(type);
        if (ids.isEmpty()) return;
        int size = isTerritory() ? FendasConfig.WAVE_SIZE.get() : FendasConfig.RANDOM_WAVE_SIZE.get();
        for (int i = 0; i < size; i++) {
            String id = ids.get(random.nextInt(ids.size()));
            Entity entity = EntityType.byString(id).map(t -> t.create(level)).orElse(null);
            if (!(entity instanceof Mob mob)) continue;

            for (int attempt = 0; attempt < 8; attempt++) {
                mob.moveTo(getX() + random.nextInt(7) - 3, getY(), getZ() + random.nextInt(7) - 3,
                        random.nextFloat() * 360.0F, 0.0F);
                if (level.noCollision(mob)) break;
                mob.moveTo(getX(), getY(), getZ(), 0.0F, 0.0F);
            }
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(blockPosition()), MobSpawnType.EVENT, null);
            // para não queimarem no sol
            mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000));
            mark(level, mob);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
            waveMobs.add(mob.getUUID());
            level.sendParticles(ParticleTypes.PORTAL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 30, 0.3, 0.6, 0.3, 0.3);
        }
        play(level, SoundEvents.PORTAL_AMBIENT, 1.0F, 1.4F);
    }

    /** Contorno brilhante, na cor do tipo da fenda, para achar os monstros dela. */
    private void mark(ServerLevel level, Mob mob) {
        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false));
        Scoreboard scoreboard = level.getScoreboard();
        String name = "fendas_" + type.id();
        PlayerTeam team = scoreboard.getPlayerTeam(name);
        if (team == null) {
            team = scoreboard.addPlayerTeam(name);
            team.setColor(type.glow);
        }
        scoreboard.addPlayerToTeam(mob.getStringUUID(), team);
    }

    private void spreadCorruption(ServerLevel level) {
        int max = FendasConfig.CORRUPTION_RADIUS.get();
        if (max == 0 || corrupted.size() >= max * max * 2) return;
        int reach = Math.min(max, 2 + corrupted.size() / 12);

        for (int attempt = 0; attempt < 3; attempt++) {
            int dx = random.nextInt(reach * 2 + 1) - reach;
            int dz = random.nextInt(reach * 2 + 1) - reach;
            if (dx * dx + dz * dz > reach * reach) continue;

            // procura o chão perto da altura da fenda
            for (int dy = 3; dy >= -4; dy--) {
                BlockPos pos = blockPosition().offset(dx, dy, dz);
                BlockState original = level.getBlockState(pos);
                if (!isNatural(original) || level.getBlockState(pos.above()).isSolid() || corrupted.containsKey(pos)) {
                    continue;
                }
                Block block = random.nextInt(8) == 0 ? type.corruptionRare : type.corruption;
                corrupted.put(pos, original);
                // sem atualizar vizinhos, para flores e mato não caírem
                level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                break;
            }
        }
    }

    private static boolean isNatural(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.SNOW_BLOCK);
    }

    /** Devolve o terreno quando a fenda deixa de existir (não quando o chunk descarrega). */
    @Override
    public void remove(RemovalReason reason) {
        if (bar != null) {
            bar.clear();
            bar = null;
        }
        if (reason.shouldDestroy() && level() instanceof ServerLevel level) {
            corrupted.forEach((pos, original) -> {
                BlockState now = level.getBlockState(pos);
                if (now.is(type.corruption) || now.is(type.corruptionRare) || now.isAir()) {
                    level.setBlock(pos, original, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            });
            corrupted.clear();
        }
        super.remove(reason);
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
        mark(level, boss);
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

    private void reward(ServerLevel level, Vec3 pos) {
        RiftRewards.drop(level, type, pos, isTerritory());
        Component message = Component.literal(type.color + type.closeMessage + " §fRecompensa da " + type.displayName + " liberada!");
        level.players().stream().filter(p -> p.distanceToSqr(pos) < 96 * 96)
                .forEach(p -> p.sendSystemMessage(message));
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
        tag.putString("Type", type.id());
        tag.putInt("Radius", radius);
        tag.putInt("Progress", progress);
        tag.putLong("ExpiresAt", expiresAt);
        tag.putInt("Wave", wave);
        ListTag mobs = new ListTag();
        waveMobs.forEach(id -> mobs.add(NbtUtils.createUUID(id)));
        tag.put("WaveMobs", mobs);
        ListTag blocks = new ListTag();
        corrupted.forEach((pos, original) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Pos", pos.asLong());
            entry.put("Original", NbtUtils.writeBlockState(original));
            blocks.add(entry);
        });
        tag.put("Corrupted", blocks);
        if (bossUuid != null) tag.putUUID("BossUUID", bossUuid);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Boss")) bossId = tag.getString("Boss");
        type = RiftType.byId(tag.getString("Type"), RiftType.forBoss(bossId));
        if (tag.contains("Radius")) radius = tag.getInt("Radius");
        progress = tag.getInt("Progress");
        expiresAt = tag.getLong("ExpiresAt");
        if (tag.hasUUID("BossUUID")) bossUuid = tag.getUUID("BossUUID");
        if (tag.contains("State")) state = State.valueOf(tag.getString("State"));
        wave = tag.getInt("Wave");
        waveMobs.clear();
        tag.getList("WaveMobs", Tag.TAG_INT_ARRAY).forEach(id -> waveMobs.add(NbtUtils.loadUUID(id)));
        corrupted.clear();
        ListTag blocks = tag.getList("Corrupted", Tag.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag entry = blocks.getCompound(i);
            corrupted.put(BlockPos.of(entry.getLong("Pos")),
                    NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), entry.getCompound("Original")));
        }
    }
}
