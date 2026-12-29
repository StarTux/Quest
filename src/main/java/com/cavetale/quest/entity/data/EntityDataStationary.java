package com.cavetale.quest.entity.data;

import net.kyori.adventure.util.TriState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Mob;

/**
 * Keep an entity in its spot. Mobs lose their awareness and never
 * despawn on their own. Mannequins cannot be moved.
 *
 * This applies to any entity. Those which do not move by themselves
 * are left alone.
 */
public final class EntityDataStationary implements EntityData {
    @Override
    public boolean apply(final Entity entity) {
        if (entity instanceof Mob mob) {
            mob.setAware(false);
            mob.setRemoveWhenFarAway(false);
            mob.setDespawnInPeacefulOverride(TriState.FALSE);
        } else if (entity instanceof Mannequin mannequin) {
            mannequin.setImmovable(true);
            mannequin.setDescription(null);
        }
        return true;
    }
}
