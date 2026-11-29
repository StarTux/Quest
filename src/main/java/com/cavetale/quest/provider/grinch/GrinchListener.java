package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.session.Session;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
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
            if (objective.getAction() == FISH) {
                fishAtPier(player, objective, run, block.getLocation());
                return;
            }
            if (objective.getAction() != BLOCK) return;
            for (final GrinchTarget target : objective.getTargets()) {
                if (!(target instanceof GrinchSite site) || !site.getPoints().contains(point) || objective.visited(run, site, point)) continue;
                switch (site) {
                case TREE_LEVER -> {
                    if (block.getType() != Material.LEVER) return;
                }
                case SNOW_LAYERS -> {
                    if (block.getType() != Material.SNOW) return;
                }
                case JUKEBOX -> {
                    if (block.getType() != Material.JUKEBOX) return;
                    player.playSound(block.getLocation(), Sound.MUSIC_DISC_LAVA_CHICKEN, 1f, 1f);
                }
                default -> { }
                }
                objective.credit(run, site, point);
                return;
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onHit(final ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball ball) || !(ball.getShooter() instanceof Player player)) return;
        if (!GrinchProvider.inWorld(player) || event.getHitEntity() == null || event.getHitEntity().getWorld() != player.getWorld()) return;
        final EntityInstance npc = plugin.getEntities().getEntityInstance(event.getHitEntity());
        if (npc == null) return;
        final GrinchCharacter character = npc.getCustomData(GrinchCharacter.class);
        if (character == null) return;
        final QuestFilterInput input = new QuestFilterInput().player(player).entity(event.getHitEntity());
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() == SNOWBALL) objective.credit(run, character);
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
            fishAtPier(player, objective, run, player.getLocation());
        });
    }

    private void fishAtPier(final Player player, final GrinchObjective objective, final PlayerQuest run, final Location target) {
        for (final GrinchTarget pierTarget : objective.getTargets()) {
            for (int i = 0; i < pierTarget.targetCount(); i++) {
                final Location pier = pierTarget instanceof GrinchCharacter character
                    ? character.spawnLocation(player.getWorld())
                    : pierTarget.location(player.getWorld(), i);
                if (player.getLocation().distanceSquared(pier) <= 64 && target.distanceSquared(pier) <= 64) {
                    player.playSound(target, Sound.ENTITY_FISHING_BOBBER_SPLASH, 1f, 1f);
                    objective.addProgress(run, 1);
                    return;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onSwing(final PlayerAnimationEvent event) {
        final Player player = event.getPlayer();
        if (event.getAnimationType() != PlayerAnimationType.ARM_SWING || !GrinchProvider.inWorld(player)) return;
        Session.forEachMatchingObjective(player, GrinchObjective.class, new QuestFilterInput().player(player), (objective, run) -> {
            if (objective.getAction() == SNOWBALL) player.launchProjectile(Snowball.class);
        });
    }
}
