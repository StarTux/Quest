package com.cavetale.quest.provider.grinch;

import com.cavetale.quest.config.SpawnLocationConfig;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.behavior.EntityBehavior;
import com.cavetale.quest.script.Script;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Mannequin;
import org.bukkit.util.Vector;

/** Move a mannequin between random points around its spawn. */
@RequiredArgsConstructor
final class GrinchWanderBehavior implements EntityBehavior {
    private final double range;
    private final double speed;
    private final boolean pauseBetweenWalks;
    private final List<Script> dialogues = new ArrayList<>();
    private double targetX;
    private double targetZ;
    private double moveX;
    private double moveZ;
    private int walkTicks;
    private int pauseTicks;
    private float pauseYaw;
    private float glanceYaw;

    void pauseForDialogue(final Script dialogue) {
        dialogues.add(dialogue);
    }

    @Override
    public int getPriority() {
        return 0;
    }

    @Override
    public boolean apply(final EntityInstance instance) {
        if (!(instance.getSpawnedEntity() instanceof Mannequin mannequin)) return false;
        if (mannequin.isImmovable()) mannequin.setImmovable(false);
        final SpawnLocationConfig origin = instance.getSpawnLocationConfig();
        final Location here = mannequin.getLocation();
        if (!origin.getWorld().equals(here.getWorld().getName())
            || Math.abs(here.getY() - origin.getY()) > 2.0
            || Math.hypot(here.getX() - origin.getX(), here.getZ() - origin.getZ()) > range) {
            walkTicks = 0;
            pauseTicks = 0;
            moveX = 0.0;
            moveZ = 0.0;
            instance.despawn();
            return true;
        }

        dialogues.removeIf(Script::isDisabled);
        if (!dialogues.isEmpty()) {
            moveX = 0.0;
            moveZ = 0.0;
            mannequin.setVelocity(mannequin.getVelocity().setX(0).setZ(0));
            return true;
        }

        if (pauseTicks > 0) {
            lookAround(mannequin);
            return true;
        }

        if (walkTicks == 0 || (!pauseBetweenWalks && Math.hypot(targetX - here.getX(), targetZ - here.getZ()) < 0.75)) {
            final ThreadLocalRandom random = ThreadLocalRandom.current();
            final double angle = random.nextDouble(2.0 * Math.PI);
            final double radius = random.nextDouble(range - 1.0);
            targetX = origin.getX() + radius * Math.cos(angle);
            targetZ = origin.getZ() + radius * Math.sin(angle);
            walkTicks = random.nextInt(30, 61);
        }
        walkTicks -= 1;

        // Smooth the requested movement before ground friction reduces it below the body-turn threshold.
        final Vector velocity = mannequin.getVelocity();
        final double dx = targetX - here.getX();
        final double dz = targetZ - here.getZ();
        final double distance = Math.max(0.75, Math.hypot(dx, dz));
        final double vx = 0.8 * moveX + 0.2 * speed * dx / distance;
        final double vz = 0.8 * moveZ + 0.2 * speed * dz / distance;
        final Location ahead = here.clone().add(vx, 0, vz);
        if ((pauseBetweenWalks && (walkTicks == 0 || Math.hypot(dx, dz) < 0.75))
            || !ahead.isChunkLoaded() || Math.hypot(ahead.getX() - origin.getX(), ahead.getZ() - origin.getZ()) > range
            || ahead.clone().subtract(0, 0.1, 0).getBlock().isPassable()) {
            if (pauseBetweenWalks) {
                walkTicks = 0;
                pauseTicks = ThreadLocalRandom.current().nextInt(40, 81);
                pauseYaw = mannequin.getYaw();
                glanceYaw = nextGlanceYaw();
            } else {
                targetX = origin.getX();
                targetZ = origin.getZ();
                walkTicks = 30;
            }
            moveX = 0.0;
            moveZ = 0.0;
            mannequin.setVelocity(velocity.setX(0).setZ(0));
            return true;
        }
        moveX = vx;
        moveZ = vz;
        mannequin.setVelocity(velocity.setX(vx).setZ(vz));
        if (Math.hypot(vx, vz) < 1.0e-4) return true;
        final float yaw = (float) Math.toDegrees(Math.atan2(-vx, vz));
        face(mannequin, yaw);
        return true;
    }

    private void lookAround(final Mannequin mannequin) {
        final Vector velocity = mannequin.getVelocity();
        mannequin.setVelocity(velocity.setX(0).setZ(0));
        final float yaw = mannequin.getYaw();
        final float turn = Location.normalizeYaw(glanceYaw - yaw);
        face(mannequin, yaw + Math.clamp(turn, -3f, 3f));
        pauseTicks -= 1;
        if (pauseTicks % 20 == 0) glanceYaw = nextGlanceYaw();
    }

    private float nextGlanceYaw() {
        return pauseYaw + ThreadLocalRandom.current().nextFloat(-60f, 60f);
    }

    private static void face(final Mannequin mannequin, final float yaw) {
        final float normalized = Location.normalizeYaw(yaw);
        mannequin.setRotation(normalized, 0f);
        mannequin.setBodyYaw(normalized);
    }
}
