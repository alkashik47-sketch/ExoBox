package com.example.examplemod;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;


public class ExoBoxEntity extends Entity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final boolean DEBUG_DISMOUNT = false;
    private int dismountDebugTicks;

    // Server-owned hull durability. A newly summoned chair starts fully repaired.
    public static final float MAX_HULL_HEALTH = 40.0F;
    private static final String HULL_HEALTH_TAG = "ExoBoxHullHealth";
    private float hullHealth = MAX_HULL_HEALTH;
    private boolean destroyedByDamage;

    // Vanilla already sends movement every tick (see ModEntities).
    // Only observers interpolate; the pilot retains immediate local movement.
    private int remoteLerpTicks;
    private double remoteX;
    private double remoteY;
    private double remoteZ;
    private float remoteYaw;
    private float remotePitch;

    // Server game time + 1; negative means retracting. Zero means fully assembled.
    static final int ASSEMBLY_TICKS = 16;
    private static final EntityDataAccessor<Long> NANO_TIME =
            SynchedEntityData.defineId(ExoBoxEntity.class, EntityDataSerializers.LONG);

    private static final EntityDataAccessor<Boolean> ENGINE_ACTIVE =
            SynchedEntityData.defineId(ExoBoxEntity.class, EntityDataSerializers.BOOLEAN);

    void beginAssembly() {
        if (!this.level().isClientSide) {
            this.entityData.set(NANO_TIME, this.level().getGameTime() + 1L);
        }
    }

    boolean isRetracting() {
        return this.entityData.get(NANO_TIME) < 0L;
    }

    boolean isAssembling() {
        return this.entityData.get(NANO_TIME) > 0L && assemblyFrame(0.0F) < ASSEMBLY_TICKS;
    }

    float assemblyFrame(float partialTick) {
        long stamp = this.entityData.get(NANO_TIME);
        if (stamp == 0L) {
            return ASSEMBLY_TICKS;
        }
        float elapsed = Mth.clamp(
                (float) (this.level().getGameTime() - (Math.abs(stamp) - 1L)) + partialTick,
                0.0F, (float) ASSEMBLY_TICKS);
        return stamp < 0L ? ASSEMBLY_TICKS - elapsed : elapsed;
    }

    boolean retract() {
        if (this.level().isClientSide || isRetracting() || isAssembling() || this.isRemoved()) {
            return false;
        }
        beginRetraction();
        return true;
    }

    private void beginRetraction() {
        // Mark before ejecting so another interaction cannot remount the chair.
        this.entityData.set(NANO_TIME, -(this.level().getGameTime() + 1L));
        this.ejectPassengers();
        stopFlight();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                NanoSounds.CLOSE, SoundSource.PLAYERS, 0.65F, 1.0F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isRemoved() || isRetracting() || this.isInvulnerableTo(source)
                || !Float.isFinite(amount) || amount <= 0.0F) {
            return false;
        }
        if (this.level().isClientSide) {
            return true;
        }

        LivingEntity rider = this.getControllingPassenger();
        Entity attacker = source.getEntity();

        // Do not allow the pilot to hit their own chair or bypass PvP/team rules.
        if (rider != null && attacker == rider) {
            return false;
        }
        if (rider instanceof Player ridingPlayer && attacker instanceof Player attackingPlayer
                && !attackingPlayer.canHarmPlayer(ridingPlayer)) {
            return false;
        }

        // The large vehicle hitbox must not absorb melee strikes or arrows
        // without consequence for its passenger. Use the original damage source
        // so armor, shields, PvP rules and normal hurt cooldowns still apply.
        // Area damage (e.g. explosions) already reaches the rider separately.
        if (rider != null && rider.isAlive() && source.getDirectEntity() != null
                && !source.is(DamageTypeTags.IS_EXPLOSION)) {
            rider.hurt(source, amount);
        }

        this.hullHealth = Math.max(0.0F, this.hullHealth - amount);
        if (this.hullHealth <= 0.0F) {
            destroyedByDamage = true;
            // Also handle damage during materialization.
            beginRetraction();
        }
        return true;
    }

    private void clearDestroyedVehicleReference() {
        if (!destroyedByDamage || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        // ExoBoxItem stores this entity UUID on the summoner. Clear only a
        // matching UUID, after the retraction completes, so one click can
        // summon a replacement and unrelated chairs remain untouched.
        for (Player player : serverLevel.getServer().getPlayerList().getPlayers()) {
            if (player.getPersistentData().hasUUID("ExoBoxUUID")
                    && this.getUUID().equals(player.getPersistentData().getUUID("ExoBoxUUID"))) {
                player.getPersistentData().remove("ExoBoxUUID");
            }
        }
    }

    @Override
    public boolean shouldBeSaved() {
        // Do not save an entity which is already being dismissed.
        return !isRetracting() && super.shouldBeSaved();
    }

    private boolean flightForward;
    private boolean flightBackward;
    private boolean flightLeft;
    private boolean flightRight;
    private boolean flightAscend;
    private boolean flightDescend;


    private int speedMode = 1;

    public void setFlightInput(
            boolean forward,
            boolean backward,
            boolean left,
            boolean right,
            boolean ascend,
            boolean descend
    ) {
        this.flightForward = forward;
        this.flightBackward = backward;
        this.flightLeft = left;
        this.flightRight = right;
        this.flightAscend = ascend;
        this.flightDescend = descend;
        if (!this.level().isClientSide) {
            this.entityData.set(ENGINE_ACTIVE, hasFlightInput());
        }
    }

    public void toggleFlightSpeed() {
        this.speedMode = (this.speedMode + 1) % 3;
    }

    public int getSpeedMode() {
        return this.speedMode;
    }

    public boolean isHalfSpeed() {
        return this.speedMode == 0;
    }


    private boolean hasFlightInput() {
        return flightForward || flightBackward || flightLeft || flightRight
                || flightAscend || flightDescend;
    }

    private boolean isRemoteObserver() {
        return this.level().isClientSide && !this.isControlledByLocalInstance();
    }

    public boolean isEngineActive() {
        return !isRetracting() && !isAssembling()
                && (isRemoteObserver() ? this.entityData.get(ENGINE_ACTIVE) : hasFlightInput());
    }

    public ExoBoxEntity(EntityType<? extends ExoBoxEntity> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }
    @Override
    protected void defineSynchedData() {
        this.entityData.define(NANO_TIME, 0L);
        this.entityData.define(ENGINE_ACTIVE, false);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch,
                       int steps, boolean teleport) {
        // Preserve corrections received by the controlling client and snap
        // large teleports. Remote movement is applied in tick(), not directly
        // in the packet handler (otherwise previous/current render positions
        // can coincide and the chair jumps instead of interpolating).
        if (!isRemoteObserver() || steps <= 0 || this.distanceToSqr(x, y, z) > 64.0D) {
            remoteLerpTicks = 0;
            super.lerpTo(x, y, z, yaw, pitch, steps, teleport);
            return;
        }

        remoteX = x;
        remoteY = y;
        remoteZ = z;
        remoteYaw = yaw;
        remotePitch = pitch;
        // A single client tick avoids the additional lag of multi-tick
        // smoothing. Vanilla Entity rendering interpolates across that tick.
        remoteLerpTicks = 1;
    }

    private void tickRemoteInterpolation() {
        if (!isRemoteObserver()) {
            remoteLerpTicks = 0;
            return;
        }
        if (remoteLerpTicks > 0) {
            double fraction = 1.0D / remoteLerpTicks;
            this.setPos(
                    Mth.lerp(fraction, this.getX(), remoteX),
                    Mth.lerp(fraction, this.getY(), remoteY),
                    Mth.lerp(fraction, this.getZ(), remoteZ));
            this.setYRot(this.getYRot()
                    + Mth.wrapDegrees(remoteYaw - this.getYRot()) / remoteLerpTicks);
            this.setXRot(this.getXRot()
                    + (remotePitch - this.getXRot()) / remoteLerpTicks);
            remoteLerpTicks--;
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {

        double distance =
                (this.getBbWidth() + passenger.getBbWidth()) / 2.0D + 0.15D;

        Vec3[] offsets = {
                new Vec3(distance, 0, 0),
                new Vec3(-distance, 0, 0),
                new Vec3(0, 0, distance),
                new Vec3(0, 0, -distance)
        };

        for (Vec3 offset : offsets) {

            Vec3 target = new Vec3(
                    this.getX() + offset.x,
                    passenger.getY(),
                    this.getZ() + offset.z
            );

            AABB targetBox = passenger.getBoundingBox()
                    .move(target.subtract(passenger.position()));

            if (this.level().noCollision(passenger, targetBox)) {
                return target;
            }
        }

        return super.getDismountLocationForPassenger(passenger);
    }
    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = this.getFirstPassenger();

        return passenger instanceof LivingEntity living
                ? living
                : null;
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        if (tag.contains(HULL_HEALTH_TAG)) {
            float savedHealth = tag.getFloat(HULL_HEALTH_TAG);
            if (Float.isFinite(savedHealth)) {
                hullHealth = Mth.clamp(savedHealth, 1.0F, MAX_HULL_HEALTH);
            }
        }
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);

        passenger.fallDistance = 0.0F;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        tag.putFloat(HULL_HEALTH_TAG, hullHealth);
    }

    @Override
    public double getPassengersRidingOffset() {
        return -0.03125D;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {

        if (isRetracting() || isAssembling()) {
            return InteractionResult.FAIL;
        }

        // Не взаимодействуем при приседании
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        // Не занимаем кресло, если игрок уже на другом транспорте
        if (player.isPassenger()) {
            return InteractionResult.PASS;
        }

        // Если кресло занято, не сажаем второго пассажира
        if (!this.getPassengers().isEmpty()) {
            return InteractionResult.PASS;
        }

        // Клиент подтверждает взаимодействие
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        // Сервер сажает игрока
        return player.startRiding(this)
                ? InteractionResult.CONSUME
                : InteractionResult.PASS;
    }
    @Override
    public boolean isPickable() {
        if (this.level().isClientSide
                && this.getControllingPassenger() instanceof Player player
                && player.isLocalPlayer()) {
            return false;
        }

        return !this.isRemoved() && !isRetracting() && !isAssembling();
    }
    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
    @Override
    public void onPassengerTurned(Entity passenger) {

        // Синхронизируем предыдущий и текущий углы кресла
        if (!isRemoteObserver()) {
            this.yRotO = passenger.yRotO;
            this.setYRot(passenger.getYRot());
        }

        // Фиксируем положение туловища игрока относительно кресла
        if (passenger instanceof LivingEntity living) {
            living.yBodyRotO = this.yRotO;
            living.setYBodyRot(this.getYRot());
        }
    }
    private void stopFlight() {
        this.setFlightInput(false, false, false, false, false, false);
        this.setDeltaMovement(Vec3.ZERO);
    }

    private String debugSide() {
        return this.level().isClientSide ? "CLIENT" : "SERVER";
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (this.getFirstPassenger() == null) {
            stopFlight();
            if (DEBUG_DISMOUNT) {
                dismountDebugTicks = 10;
                LOGGER.info("[ExoBox dismount] {} id={} uuid={} chair={} passenger={}",
                        debugSide(), this.getId(), this.getUUID(), this.position(), passenger.position());
            }
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.DISCARDED
                && !this.level().isClientSide && !isRetracting()) {
            LOGGER.warn("ExoBox discard trace",
                    new Exception("ExoBox removal source"));
        }
        if (DEBUG_DISMOUNT && !this.isRemoved()) {
            LOGGER.info("[ExoBox remove] {} id={} uuid={} reason={} chair={}",
                    debugSide(), this.getId(), this.getUUID(), reason, this.position());
        }
        super.remove(reason);
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 beforeRemoteInterpolation = this.position();
        tickRemoteInterpolation();

        if (isRetracting()) {
            stopFlight();
            if (!this.level().isClientSide && assemblyFrame(0.0F) <= 0.0F) {
                clearDestroyedVehicleReference();
                this.discard();
            }
            return;
        }

        if (isAssembling()) {
            // The player already rides the chair; hold position during materialization.
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (!this.level().isClientSide && this.entityData.get(NANO_TIME) > 0L) {
            this.entityData.set(NANO_TIME, 0L);
        }

        if (DEBUG_DISMOUNT && dismountDebugTicks > 0) {
            if (dismountDebugTicks == 10 || dismountDebugTicks == 6 || dismountDebugTicks == 1) {
                LOGGER.info("[ExoBox after dismount] {} id={} uuid={} tick={} chair={} occupied={}",
                        debugSide(), this.getId(), this.getUUID(), 11 - dismountDebugTicks,
                        this.position(), this.getFirstPassenger() != null);
            }
            dismountDebugTicks--;
        }

        Entity passenger = this.getFirstPassenger();

        // Clear all input on both sides, even if the empty chair is not locally controlled.
        if (!(passenger instanceof Player player)) {
            stopFlight();
            return;
        }

        if (!this.isControlledByLocalInstance()) {
            // Other clients receive the engine state from the server instead
            // of their own keyboard. Keep remote particles visual-only.
            if (isRemoteObserver() && isEngineActive()
                    && this.getY() >= beforeRemoteInterpolation.y - 0.0001D) {
                spawnEngineParticles(beforeRemoteInterpolation);
            }
            return;
        }

        // Получаем горизонтальное направление взгляда игрока
        double yaw = Math.toRadians(player.getYRot());

        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);

        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);

        double x = 0.0D;
        double y = 0.0D;
        double z = 0.0D;

        // Горизонтальное движение
        if (flightForward) {
            x += forwardX;
            z += forwardZ;
        }

        if (flightBackward) {
            x -= forwardX;
            z -= forwardZ;
        }

        if (flightRight) {
            x += rightX;
            z += rightZ;
        }

        if (flightLeft) {
            x -= rightX;
            z -= rightZ;
        }

        // Вертикальное движение
        if (flightAscend) {
            y += 1.0D;
        }

        if (flightDescend) {
            y -= 1.0D;
        }

        // Нормализуем направление, чтобы диагонали не были быстрее
        Vec3 movement = new Vec3(x, y, z);

        if (movement.lengthSqr() > 1.0D) {
            movement = movement.normalize();
        }

        // Выбираем скорость
        double speed = switch (speedMode) {
            case 0 -> 0.3D;
            case 2 -> 1.2D;
            default -> 0.6D;
        };

        // Перемещаем кресло с учётом столкновений
        Vec3 previousPosition = this.position();
        this.move(MoverType.SELF, movement.scale(speed));
        if (this.level().isClientSide) {
            this.syncPacketPositionCodec(
                    this.getX(),
                    this.getY(),
                    this.getZ()
            );
        }

        // Visual particles only: no changes to movement or collisions.
        if (this.level().isClientSide && this.isEngineActive() && y >= 0.0D) {
            spawnEngineParticles(previousPosition);
        }
    }

    private static final int ENGINE_PARTICLES_PER_TICK = 4;
    private static final double ENGINE_EXHAUST_Y = -0.375D;

    private void spawnEngineParticles(Vec3 previousPosition) {
        Vec3 currentPosition = this.position();

        for (int i = 0; i < ENGINE_PARTICLES_PER_TICK; i++) {
            // Distribute particles along the distance travelled this tick.
            Vec3 direction = new Vec3(
                    currentPosition.x - previousPosition.x,
                    0.0D,
                    currentPosition.z - previousPosition.z
            ).normalize();

            Vec3 origin = currentPosition.subtract(
                    direction.scale(0.46875D)
            );

            double x = origin.x + (this.random.nextDouble() - 0.5D) * 0.12D;
            double y = origin.y + ENGINE_EXHAUST_Y;
            double z = origin.z + (this.random.nextDouble() - 0.5D) * 0.12D;

            double vx = (this.random.nextDouble() - 0.5D) * 0.07D;
            double vy = -0.15D - this.random.nextDouble() * 0.12D;
            double vz = (this.random.nextDouble() - 0.5D) * 0.07D;

            this.level().addParticle(
                    ModParticles.PLASMA.get(),
                    x, y, z, vx, vy, vz
            );
        }
    }
}