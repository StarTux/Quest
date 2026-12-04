package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.session.Session;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import static com.cavetale.quest.provider.grinch.GrinchObjective.Action.*;

@RequiredArgsConstructor
final class GrinchListener implements Listener {
    private final QuestPlugin plugin;

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
    private void onClick(final PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        final Player player = event.getPlayer();
        if (!GrinchProvider.inWorld(player)) return;
        final Block block = event.getClickedBlock();
        if (block == null) return;
        final QuestFilterInput input = new QuestFilterInput().player(player).block(block).itemStack(event.getItem());
        final Action action = event.getAction();
        if (action == Action.LEFT_CLICK_BLOCK || action == Action.RIGHT_CLICK_BLOCK) {
            Session.forEachMatchingObjective(player, GrinchMaterialBlockObjective.class, input, (objective, run) -> {
                if (objective.creditBlock(run, action, block)) {
                    player.playSound(block.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                }
            });
        }
        if (action == Action.RIGHT_CLICK_BLOCK) {
            onSiteClick(input);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
    private void onFrameClick(final PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !(event.getRightClicked() instanceof ItemFrame frame)) return;
        final Player player = event.getPlayer();
        if (!GrinchProvider.inWorld(player)) return;
        onSiteClick(new QuestFilterInput().player(player)
                    .block(frame.getLocation().getBlock())
                    .entity(frame)
                    .itemStack(player.getInventory().getItemInMainHand()));
    }

    private void onSiteClick(final QuestFilterInput input) {
        final Player player = input.player();
        final Block block = input.block();
        final Vec3i point = Vec3i.of(block);
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() == FISH && input.entity() == null) {
                fishAtPier(player, objective, run, block.getLocation());
                return;
            }
            if (objective.getAction() != BLOCK) return;
            for (final GrinchTarget target : objective.getTargets()) {
                if (!(target instanceof GrinchSite site) || !site.getPoints().contains(point) || objective.visited(run, site, point)) continue;
                switch (site) {
                case JUKEBOX -> player.playSound(block.getLocation(), Sound.MUSIC_DISC_LAVA_CHICKEN, 1f, 1f);
                case PUMPKINS -> {
                    player.playSound(block.getLocation(), Sound.BLOCK_PUMPKIN_CARVE, 1f, 1f);
                    Bukkit.getScheduler().runTask(
                        plugin,
                        () -> player.sendBlockChange(block.getLocation(), Material.CARVED_PUMPKIN.createBlockData())
                    );
                }
                default -> player.playSound(block.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                }
                objective.credit(run, site, point);
                return;
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
    private void onHit(final ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball ball) || !(ball.getShooter() instanceof Player player)) return;
        if (!GrinchProvider.inWorld(player) || event.getHitEntity() == null || event.getHitEntity().getWorld() != player.getWorld()) return;
        final EntityInstance npc = plugin.getEntities().getEntityInstance(event.getHitEntity());
        if (npc == null) return;
        final GrinchCharacter character = npc.getCustomData(GrinchCharacter.class);
        if (character == null) return;
        final QuestFilterInput input = new QuestFilterInput().player(player).entity(event.getHitEntity());
        Session.forEachMatchingObjective(
            player, GrinchObjective.class, input,
            (objective, run) -> {
                if (objective.getAction() == SNOWBALL) {
                    player.playSound(player, Sound.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.MASTER, 1f, 1f);
                    objective.credit(run, character);
                }
            }
        );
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
                    player.playSound(target, Sound.ENTITY_FISHING_BOBBER_SPLASH, SoundCategory.MASTER, 1f, 1f);
                    objective.addProgress(run, 1);
                    return;
                }
            }
        }
    }
}
