package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.session.Session;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.Jukebox;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.GenericGameEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.scheduler.BukkitRunnable;
import static com.cavetale.quest.provider.grinch.GrinchObjective.Action.*;

@RequiredArgsConstructor
final class GrinchListener implements Listener {
    private final QuestPlugin plugin;

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onClick(final PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        final Player player = event.getPlayer();
        if (!GrinchProvider.inWorld(player)) return;
        final Block block = event.getClickedBlock();
        final Vec3i point = Vec3i.of(block);
        final QuestFilterInput input = new QuestFilterInput().player(player).block(block).itemStack(event.getItem());
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() != BLOCK || !objective.getSite().getPoints().contains(point)) return;
            if (!objective.getAcceptsItem().test(event.getItem())) return;
            switch (objective.getSite()) {
            case TREE_LEVER -> {
                if (block.getType() != Material.LEVER) return;
            }
            case SNOW_LAYERS -> {
                if (block.getType() != Material.SNOW) return;
            }
            case JUKEBOX -> {
                if (!(block.getState() instanceof Jukebox jukebox) || !jukebox.getRecord().isEmpty()) return;
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (block.getState() instanceof Jukebox playing && playing.getRecord().getType() == Material.MUSIC_DISC_LAVA_CHICKEN) {
                        objective.credit(run, point);
                    }
                });
                return;
            }
            default -> { }
            }
            objective.credit(run, point);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onHit(final ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball ball) || !(ball.getShooter() instanceof Player player)) return;
        if (!GrinchProvider.inWorld(player) || event.getHitEntity() == null || event.getHitEntity().getWorld() != player.getWorld()) return;
        final EntityInstance npc = plugin.getEntities().getEntityInstance(event.getHitEntity());
        if (npc == null || npc.getCustomData(GrinchSite.class) != GrinchSite.KIDS) return;
        final Vec3i point = npc.getSpawnLocationConfig().toVec3i();
        final QuestFilterInput input = new QuestFilterInput().player(player).entity(event.getHitEntity());
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() == SNOWBALL) objective.credit(run, point);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onFish(final PlayerFishEvent event) {
        final Player player = event.getPlayer();
        if (!GrinchProvider.inWorld(player) || event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        if (!(event.getCaught() instanceof Item item) || !Tag.ITEMS_FISHES.isTagged(item.getItemStack().getType())) return;
        final QuestFilterInput input = new QuestFilterInput().player(player).entity(item).itemStack(item.getItemStack());
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() != FISH) return;
            final Location here = player.getLocation();
            for (final Vec3i point : objective.getSite().getPoints()) {
                if (point.toCenterLocation(player.getWorld()).distanceSquared(here) <= 8 * 8) {
                    objective.addProgress(run, 1);
                    return;
                }
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onHorn(final GenericGameEvent event) {
        if (event.getEvent() != GameEvent.INSTRUMENT_PLAY || !(event.getEntity() instanceof Player player)) return;
        if (!GrinchProvider.inWorld(player)) return;
        final QuestFilterInput input = new QuestFilterInput().player(player);
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() != HORN) return;
            // TODO Tune the herd's hearing distance on the finished map.
            for (final Vec3i point : objective.getSite().getPoints()) {
                if (point.toCenterLocation(player.getWorld()).distanceSquared(event.getLocation()) <= 16 * 16) {
                    objective.credit(run, point);
                }
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onDrop(final PlayerDropItemEvent event) {
        final Player player = event.getPlayer();
        final Item item = event.getItemDrop();
        // TODO Confirm the pebble item with the map builder; flint is the provisional item.
        if (!GrinchProvider.inWorld(player) || item.getItemStack().getType() != Material.FLINT) return;
        final QuestFilterInput input = new QuestFilterInput().player(player).entity(item).itemStack(item.getItemStack());
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() != DROP) return;
            new BukkitRunnable() {
                private int ticks;

                @Override
                public void run() {
                    if (!item.isValid() || !run.isActive() || run.getCurrentObjective() != objective
                        || !GrinchProvider.inWorld(player) || ticks++ >= 100) {
                        cancel();
                    } else if (item.isOnGround()) {
                        final Location ground = item.getLocation().subtract(0, 0.1, 0);
                        if (ground.getWorld() == player.getWorld()) objective.credit(run, Vec3i.of(ground));
                        cancel();
                    }
                }
            }.runTaskTimer(plugin, 1L, 1L);
        });
    }
}
