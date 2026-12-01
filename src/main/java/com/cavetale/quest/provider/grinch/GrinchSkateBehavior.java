package com.cavetale.quest.provider.grinch;

import com.cavetale.quest.config.SpawnLocationConfig;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.behavior.EntityBehavior;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.entity.Mannequin;
import org.bukkit.util.Vector;

/** Glide between random points on the rink around this skater's spawn. */
final class GrinchSkateBehavior implements EntityBehavior {
    private static final double RADIUS = 6.0;
    private static final double SPEED = 0.18;
    private double targetX;
    private double targetZ;
    private int ticksRemaining;

    @Override
    public int getPriority() {
        return 0;
    }

    @Override
    public boolean apply(final EntityInstance instance) {
        if (!(instance.getSpawnedEntity() instanceof Mannequin skater)) return false;
        final SpawnLocationConfig origin = instance.getSpawnLocationConfig();
        final Location here = skater.getLocation();
        if (!origin.getWorld().equals(here.getWorld().getName())
            || Math.abs(here.getY() - origin.getY()) > 2.0
            || Math.hypot(here.getX() - origin.getX(), here.getZ() - origin.getZ()) > RADIUS) {
            ticksRemaining = 0;
            instance.despawn();
            return true;
        }

        if (ticksRemaining <= 0 || Math.hypot(targetX - here.getX(), targetZ - here.getZ()) < 0.75) {
            final ThreadLocalRandom random = ThreadLocalRandom.current();
            final double angle = random.nextDouble(2.0 * Math.PI);
            final double radius = random.nextDouble(RADIUS - 1.0);
            targetX = origin.getX() + radius * Math.cos(angle);
            targetZ = origin.getZ() + radius * Math.sin(angle);
            ticksRemaining = random.nextInt(30, 61);
        }
        ticksRemaining -= 1;

        // Ease into each turn, keeping gravity and block collisions in charge of the glide.
        final Vector velocity = skater.getVelocity();
        final double dx = targetX - here.getX();
        final double dz = targetZ - here.getZ();
        final double distance = Math.max(0.75, Math.hypot(dx, dz));
        final double vx = 0.8 * velocity.getX() + 0.2 * SPEED * dx / distance;
        final double vz = 0.8 * velocity.getZ() + 0.2 * SPEED * dz / distance;
        final Location ahead = here.clone().add(vx, 0, vz);
        if (!ahead.isChunkLoaded() || Math.hypot(ahead.getX() - origin.getX(), ahead.getZ() - origin.getZ()) > RADIUS
            || ahead.clone().subtract(0, 0.1, 0).getBlock().isPassable()) {
            targetX = origin.getX();
            targetZ = origin.getZ();
            ticksRemaining = 30;
            skater.setVelocity(velocity.setX(0).setZ(0));
            return true;
        }
        skater.setVelocity(velocity.setX(vx).setZ(vz));
        final float yaw = (float) Math.toDegrees(Math.atan2(-vx, vz));
        skater.setRotation(yaw, 0f);
        skater.setBodyYaw(yaw);
        return true;
    }
}
