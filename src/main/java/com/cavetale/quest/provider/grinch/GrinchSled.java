package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.config.EntityConfig;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.EntityTrigger;
import com.cavetale.quest.entity.behavior.EntityBehavior;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.util.Vector;

/** The boat owns the passenger. Only the boat is ticked by the entity manager. */
@RequiredArgsConstructor
final class GrinchSled implements EntityBehavior, EntityTrigger {
    record Course(Vec3i start, float downhillYaw, Cuboid bounds, EntityType boatEntityType) {
        Course {
            if (!bounds.contains(start)) throw new IllegalArgumentException("Sled start outside course: " + start);
        }
    }

    private static final double SPEED = 0.3; // Horizontal blocks per tick; gravity controls the descent.
    private static final int STALL_TICKS = 20;
    private static final double MIN_FORWARD_PROGRESS = 0.5;
    private static final double HOP_VELOCITY = 0.3;
    private final Course course;
    private final EntityInstance kid;
    private double lastForwardPosition;
    private int ticksWithoutProgress;
    private boolean triedHop;

    EntityInstance createBoat() {
        final EntityConfig config = new EntityConfig(course.boatEntityType());
        config.protectFromDamage();
        config.addEntityBehavior(this);
        config.addEntityTrigger(this);
        return new EntityInstance(config, kid.getSpawnLocationConfig(), kid.getViewership());
    }

    @Override
    public void onEntitySpawned(final EntityInstance instance, final Entity boat) {
        lastForwardPosition = forwardPosition(boat.getLocation());
        ticksWithoutProgress = 0;
        triedHop = false;
        kid.enable();
        if (kid.isSpawned()) boat.addPassenger(kid.getSpawnedEntity());
    }

    @Override
    public void onEntityRemoved(final EntityInstance instance, final Entity boat) {
        kid.disable();
    }

    @Override
    public int getPriority() {
        return 0;
    }

    private double forwardPosition(final Location location) {
        final double heading = Math.toRadians(course.downhillYaw());
        return location.getX() * -Math.sin(heading) + location.getZ() * Math.cos(heading);
    }

    @Override
    public boolean apply(final EntityInstance instance) {
        final Entity boat = instance.getSpawnedEntity();
        final Entity rider = kid.getSpawnedEntity();
        final Location here = boat.getLocation();
        if (rider == null || !rider.isValid() || rider.getVehicle() != boat
            || !course.bounds().contains(here) || !course.bounds().contains(rider.getLocation())
            || !GrinchProvider.WORLD.equals(here.getWorld().getName())) {
            // Removing the boat also removes the kid. EntityInstance retries the start next tick.
            instance.despawn();
            return true;
        }
        for (final Entity passenger : boat.getPassengers()) {
            if (!passenger.equals(rider)) boat.removePassenger(passenger);
        }
        final double heading = Math.toRadians(course.downhillYaw());
        final double dx = -Math.sin(heading);
        final double dz = Math.cos(heading);
        // Measure actual travel along the course. A boat pushing a wall still receives velocity every tick.
        final double forwardPosition = forwardPosition(here);
        double verticalSpeed = boat.getVelocity().getY();
        if (forwardPosition >= lastForwardPosition + MIN_FORWARD_PROGRESS) {
            lastForwardPosition = forwardPosition;
            ticksWithoutProgress = 0;
            triedHop = false;
        } else if (++ticksWithoutProgress >= STALL_TICKS) {
            if (triedHop) {
                instance.despawn();
                return true;
            }
            verticalSpeed = Math.max(verticalSpeed, HOP_VELOCITY);
            triedHop = true;
            ticksWithoutProgress = 0;
        }
        final Vector velocity = new Vector(dx * SPEED, verticalSpeed, dz * SPEED);
        if (!here.clone().add(velocity).isChunkLoaded()) {
            instance.despawn();
            return true;
        }
        boat.setRotation(course.downhillYaw(), 0f);
        boat.setVelocity(velocity);
        return true;
    }
}
