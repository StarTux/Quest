package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.objective.Objective;
import com.cavetale.quest.session.PlayerQuest;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import org.bukkit.Location;

@Getter
class GrinchObjective extends Objective {
    enum Action { TALK, BLOCK, NPC, SNOWBALL_SUPPLY, SNOWBALL, PICKUP, FISH, MINIGAME }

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
        this(title, action, lines, switch (action) {
        case TALK -> 1;
        case FISH -> 2;
        default -> Math.max(1, Arrays.stream(targets).mapToInt(GrinchTarget::targetCount).sum());
        }, targets);
        if (targets.length == 0) throw new IllegalArgumentException("Objective needs a target");
        setCustomData(ArrowTarget.class, this::nextLocation);
    }

    GrinchObjective(final String title, final Action action, final List<String> lines, final int amount,
                    final GrinchTarget... targets) {
        super(amount);
        this.descriptionTemplate = title;
        this.targets = List.of(targets);
        this.action = action;
        this.lines = lines;
    }

    private Location nextLocation(final PlayerQuest run) {
        final Location player = run.getPlayer().getLocation();
        Location closest = null;
        for (final GrinchTarget target : targets) {
            for (int i = 0; i < target.targetCount(); i++) {
                if (visited(run, target.progressKey(i))) continue;
                final Location location = target.location(player.getWorld(), i);
                if (location.getWorld() != player.getWorld()) continue;
                if (closest == null || player.distanceSquared(location) < player.distanceSquared(closest)) closest = location;
            }
        }
        return closest;
    }

    boolean isConfigured() {
        return targets.stream().allMatch(target -> target.targetCount() > 0);
    }

    private boolean visited(final PlayerQuest run, final String progressKey) {
        return run.getCurrentObjectiveProgress().getInteger(progressKey) != 0;
    }

    boolean visited(final PlayerQuest run, final GrinchSite site, final Vec3i point) {
        final int index = site.getPoints().indexOf(point);
        return index >= 0 && visited(run, site.progressKey(index));
    }

    void credit(final PlayerQuest run, final GrinchCharacter character) {
        credit(run, character, 0);
    }

    void credit(final PlayerQuest run, final GrinchSite site, final Vec3i point) {
        credit(run, site, site.getPoints().indexOf(point));
    }

    private void credit(final PlayerQuest run, final GrinchTarget target, final int index) {
        if (!targets.contains(target) || index < 0 || index >= target.targetCount()) return;
        credit(run, target.progressKey(index));
    }

    final boolean credit(final PlayerQuest run, final String progressKey) {
        if (!run.isActive() || run.getCurrentObjective() != this || !GrinchProvider.inWorld(run.getPlayer())) return false;
        if (visited(run, progressKey)) return false;
        run.getCurrentObjectiveProgress().setInteger(progressKey, 1);
        addProgress(run, 1);
        return true;
    }
}
