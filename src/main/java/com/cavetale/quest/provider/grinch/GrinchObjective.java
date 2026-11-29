package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.objective.Objective;
import com.cavetale.quest.session.PlayerQuest;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import org.bukkit.Location;

@Getter
final class GrinchObjective extends Objective {
    enum Action { TALK, BLOCK, NPC, SNOWBALL, PICKUP, FISH, MINIGAME }

    @FunctionalInterface
    interface ArrowTarget {
        Location resolve(PlayerQuest run);
    }

    private final String descriptionTemplate;
    private final List<GrinchTarget> targets;
    private final Action action;
    private final List<String> lines;

    GrinchObjective(final String title, final Action action, final List<String> lines,
                    final GrinchTarget... targets) {
        super(switch (action) {
        case TALK, PICKUP -> 1;
        case FISH -> 2;
        default -> Math.max(1, Arrays.stream(targets).mapToInt(target -> target.getPoints().size()).sum());
        });
        this.descriptionTemplate = title;
        if (targets.length == 0) throw new IllegalArgumentException("Objective needs a target");
        this.targets = List.of(targets);
        this.action = action;
        this.lines = lines;
        setCustomData(ArrowTarget.class, this::nextLocation);
    }

    private Location nextLocation(final PlayerQuest run) {
        final Location player = run.getPlayer().getLocation();
        Location closest = null;
        for (final GrinchTarget target : targets) {
            for (final Vec3i point : target.getPoints()) {
                if (visited(run, target, point)) continue;
                final Location location = target.location(player.getWorld(), point);
                if (location.getWorld() != player.getWorld()) continue;
                if (closest == null || player.distanceSquared(location) < player.distanceSquared(closest)) closest = location;
            }
        }
        return closest;
    }

    private static String key(final Vec3i point) {
        return point.x + "," + point.y + "," + point.z;
    }

    boolean isConfigured() {
        return targets.stream().noneMatch(target -> target.getPoints().isEmpty());
    }

    boolean visited(final PlayerQuest run, final GrinchTarget target, final Vec3i point) {
        if (run.getCurrentObjectiveProgress().getInteger(key(point)) != 0) return true;
        return target instanceof GrinchCharacter character
            && run.getCurrentObjectiveProgress().getInteger(character.name()) != 0;
    }

    void credit(final PlayerQuest run, final GrinchTarget target, final Vec3i point) {
        if (!run.isActive() || run.getCurrentObjective() != this || !GrinchProvider.inWorld(run.getPlayer())) return;
        if (!targets.contains(target) || !target.getPoints().contains(point) || visited(run, target, point)) return;
        final String progressKey = target instanceof GrinchCharacter character ? character.name() : key(point);
        run.getCurrentObjectiveProgress().setInteger(progressKey, 1);
        addProgress(run, 1);
    }
}
