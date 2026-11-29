package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.objective.Objective;
import com.cavetale.quest.session.PlayerQuest;
import java.util.List;
import java.util.function.Predicate;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

@Getter
final class GrinchObjective extends Objective {
    enum Action { TALK, BLOCK, NPC, SNOWBALL, DROP, FISH, HORN, MINIGAME }

    @FunctionalInterface
    interface ArrowTarget {
        Location resolve(PlayerQuest run);
    }

    private final String descriptionTemplate;
    private final GrinchSite site;
    private final Action action;
    private final Predicate<ItemStack> acceptsItem;
    private final List<String> lines;

    GrinchObjective(final String title, final GrinchSite site, final Action action,
                    final Predicate<ItemStack> acceptsItem, final List<String> lines) {
        super(switch (action) {
        case TALK -> 1;
        case FISH -> 2;
        default -> Math.max(1, site.getPoints().size());
        });
        this.descriptionTemplate = title;
        this.site = site;
        this.action = action;
        this.acceptsItem = acceptsItem;
        this.lines = lines;
        setCustomData(ArrowTarget.class, this::nextLocation);
    }

    private Location nextLocation(final PlayerQuest run) {
        final Location player = run.getPlayer().getLocation();
        Location closest = null;
        for (final Vec3i point : site.getPoints()) {
            if (visited(run, point)) continue;
            final EntityInstance npc = site.getNpcs().get(point);
            final Location location = npc != null && npc.isSpawned()
                ? npc.getSpawnedEntity().getLocation()
                : point.toCenterLocation(player.getWorld());
            if (location.getWorld() != player.getWorld()) continue;
            if (closest == null || player.distanceSquared(location) < player.distanceSquared(closest)) closest = location;
        }
        return closest;
    }

    private static String key(final Vec3i point) {
        return point.x + "," + point.y + "," + point.z;
    }

    boolean visited(final PlayerQuest run, final Vec3i point) {
        return run.getCurrentObjectiveProgress().getInteger(key(point)) != 0;
    }

    void credit(final PlayerQuest run, final Vec3i point) {
        if (!run.isActive() || run.getCurrentObjective() != this || !GrinchProvider.inWorld(run.getPlayer())) return;
        if (!site.getPoints().contains(point) || visited(run, point)) return;
        run.getCurrentObjectiveProgress().setInteger(key(point), 1);
        addProgress(run, 1);
    }
}
