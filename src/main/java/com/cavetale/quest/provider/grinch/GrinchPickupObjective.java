package com.cavetale.quest.provider.grinch;

import com.cavetale.core.event.item.PlayerReceiveItemsEvent;
import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.config.EntityConfig;
import com.cavetale.quest.config.SpawnLocationConfig;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.behavior.EntityBehaviorSpin;
import com.cavetale.quest.entity.data.EntityDataItemDisplay;
import com.cavetale.quest.entity.data.EntityDataScale;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.viewer.Viewership;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import static com.cavetale.quest.QuestPlugin.questPlugin;

final class GrinchPickupObjective extends GrinchObjective {
    private final GrinchSite site;
    private final List<ItemStack> items;
    private boolean giveItem;

    private static final class Displays {
        private final Map<Vec3i, EntityInstance> byPoint = new HashMap<>();
    }

    GrinchPickupObjective(final String title, final GrinchSite site, final ItemStack... items) {
        super(title, Action.PICKUP, List.of(), site);
        this.site = site;
        this.items = List.of(items);
    }

    private ItemStack itemAt(final Vec3i point) {
        return items.get(site.indexOf(point) % items.size());
    }

    GrinchPickupObjective giveItemOnPickup() {
        giveItem = true;
        return this;
    }

    @Override
    public void activateForPlayer(final PlayerQuest run) {
        final Displays displays = run.getCustomData(Displays.class, Displays::new);
        for (final Cuboid area : site.getAreas()) {
            final Vec3i point = area.getCenter();
            if (visited(run, site, point) || displays.byPoint.containsKey(point)) continue;
            final EntityConfig config = new EntityConfig(EntityType.ITEM_DISPLAY);
            config.addEntityData(new EntityDataItemDisplay(itemAt(point)));
            config.addEntityData(new EntityDataScale(0.5));
            config.addEntityBehavior(new EntityBehaviorSpin(1, 4f));
            final SpawnLocationConfig spawn = new SpawnLocationConfig(null, GrinchProvider.WORLD, point.x + 0.5, point.y + 0.5, point.z + 0.5);
            final EntityInstance display = new EntityInstance(config, spawn, Viewership.single(run.getSession().getUuid()));
            displays.byPoint.put(point, display);
            questPlugin().getEntities().enableEntityInstance(display);
        }
    }

    @Override
    public void deactivateForPlayer(final PlayerQuest run) {
        final Displays displays = run.getCustomData(Displays.class, Displays::new);
        for (final EntityInstance display : displays.byPoint.values()) {
            questPlugin().getEntities().disableEntityInstance(display);
        }
        run.removeCustomData(Displays.class);
    }

    @Override
    public void tick(final PlayerQuest run) {
        final Player player = run.getPlayer();
        if (!GrinchProvider.inWorld(player)) return;
        final BoundingBox reach = player.getBoundingBox().expand(0.25);
        final Displays displays = run.getCustomData(Displays.class, Displays::new);
        final Iterator<Map.Entry<Vec3i, EntityInstance>> iterator = displays.byPoint.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<Vec3i, EntityInstance> entry = iterator.next();
            if (!entry.getValue().isSpawned()) continue;
            final Vec3i point = entry.getKey();
            if (!reach.contains(point.x + 0.5, point.y + 0.5, point.z + 0.5)) continue;
            final EntityInstance display = entry.getValue();
            iterator.remove();
            questPlugin().getEntities().disableEntityInstance(display);
            final ItemStack item = itemAt(point);
            final Location location = point.toCenterLocation(player.getWorld());
            player.spawnParticle(Particle.ITEM, location, 12, 0.15, 0.15, 0.15, 0.04, item);
            player.playSound(location, Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
            credit(run, site, point);
            if (giveItem) PlayerReceiveItemsEvent.receiveItems(player, List.of(item.clone()));
            return;
        }
    }
}
