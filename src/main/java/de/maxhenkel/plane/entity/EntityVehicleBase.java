package de.maxhenkel.plane.entity;

import com.google.common.collect.ImmutableList;
import de.maxhenkel.plane.PlaneMod;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class EntityVehicleBase extends Entity {

    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;

    protected float deltaRotation;

    public EntityVehicleBase(EntityType type, Level worldIn) {
        super(type, worldIn);
        this.blocksBuilding = true;
    }

    @Override
    public float maxUpStep() {
        return 0.6F;
    }

    @Override
    public void tick() {
        super.tick();
        this.tickLerp();
    }

    public Player getDriver() {
        List<Entity> passengers = getPassengers();
        if (passengers.size() <= 0) {
            return null;
        }

        if (passengers.get(0) instanceof Player) {
            return (Player) passengers.get(0);
        }

        return null;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        List<Entity> p = new ArrayList<>(passengers);
        p.add(passenger);
        passengers = ImmutableList.copyOf(p);

        if (isLocalClientAuthoritative() && lerpSteps > 0) {
            lerpSteps = 0;
            snapTo(lerpX, lerpY, lerpZ, (float) lerpYRot, (float) lerpXRot);
        }
    }

    public abstract int getPassengerSize();

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < getPassengerSize();
    }

    private void tickLerp() {
        if (isLocalClientAuthoritative()) {
            lerpSteps = 0;
            syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
        }

        if (lerpSteps > 0) {
            double x = getX() + (lerpX - getX()) / (double) lerpSteps;
            double y = getY() + (lerpY - getY()) / (double) lerpSteps;
            double z = getZ() + (lerpZ - getZ()) / (double) lerpSteps;
            double ry = Mth.wrapDegrees(lerpYRot - (double) getYRot());
            setYRot((float) ((double) getYRot() + ry / (double) lerpSteps));
            setXRot((float) ((double) getXRot() + (lerpXRot - (double) getXRot()) / (double) lerpSteps));
            --lerpSteps;
            setPos(x, y, z);
            setRot(getYRot(), getXRot());
        }
    }

    @Override
    public void moveOrInterpolateTo(Vec3 pos, float yaw, float pitch) {
        this.lerpX = pos.x;
        this.lerpY = pos.y;
        this.lerpZ = pos.z;
        this.lerpYRot = yaw;
        this.lerpXRot = pitch;
        this.lerpSteps = 10;
    }

    protected void applyOriantationsToEntity(Entity entityToUpdate) {
        entityToUpdate.setYBodyRot(getYRot());
        float f = Mth.wrapDegrees(entityToUpdate.getYRot() - getYRot());
        float f1 = Math.clamp(f, -130.0F, 130.0F);
        entityToUpdate.yRotO += f1 - f;
        entityToUpdate.setYRot(entityToUpdate.getYRot() + f1 - f);
        entityToUpdate.setYHeadRot(entityToUpdate.getYRot());
    }

    @Override
    public void onPassengerTurned(Entity entityToUpdate) {
        this.applyOriantationsToEntity(entityToUpdate);
    }

    public abstract Vec3[] getPlayerOffsets();

    @Override
    public void positionRider(Entity passenger, MoveFunction moveFunction) {
        if (!hasPassenger(passenger)) {
            return;
        }

        List<Entity> passengers = getPassengers();

        if (passengers.size() > 0) {
            int i = passengers.indexOf(passenger);

            Vec3 offset = getPlayerOffsets()[i];
            offset = offset.yRot((float) -Math.toRadians(getYRot()));

            passenger.setPos(getX() + offset.x, getY() + offset.y, getZ() + offset.z);
            passenger.setYRot(passenger.getYRot() + deltaRotation);
            passenger.setYHeadRot(passenger.getYHeadRot() + deltaRotation);
        }

        applyOriantationsToEntity(passenger);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getDriver();
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        if (PlaneMod.SERVER_CONFIG.planeToPlaneCollision.get()) {
            return entity instanceof EntityVehicleBase;
        }
        return false;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity p_423659_) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (!player.isShiftKeyDown()) {
            if (player.getVehicle() != this) {
                if (!level().isClientSide()) {
                    player.startRiding(this);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }
}
