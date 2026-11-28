package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.session.Session;
import org.bukkit.entity.Item;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class ObjectiveListener implements Listener {
    private void count(final Class<? extends Objective> type, final QuestFilterInput input) {
        Session.forEachMatchingObjective(input.player(), type, input, (objective, run) -> objective.addProgress(run, 1));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(final BlockBreakEvent event) {
        final Player player = event.getPlayer();
        count(BreakBlockObjective.class, new QuestFilterInput().player(player).block(event.getBlock())
              .itemStack(player.getInventory().getItemInMainHand()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(final PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.LEFT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        count(ClickBlockObjective.class, new QuestFilterInput().player(event.getPlayer()).block(event.getClickedBlock()).itemStack(event.getItem()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerFish(final PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH || !(event.getCaught() instanceof Item catchItem)) return;
        count(CatchFishObjective.class, new QuestFilterInput().player(event.getPlayer()).entity(catchItem).itemStack(catchItem.getItemStack()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(final PlayerItemConsumeEvent event) {
        count(ConsumeItemObjective.class, new QuestFilterInput().player(event.getPlayer()).itemStack(event.getItem()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(final EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        final Player killer = mob.getKiller();
        if (killer == null) return;
        count(KillMobObjective.class, new QuestFilterInput().player(killer).entity(mob));
    }
}
