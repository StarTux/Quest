package com.cavetale.quest.entity.behavior;

import com.cavetale.quest.entity.EntityInstance;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class EntityRevertBehavior implements EntityBehavior {
    private int priority;

    @Override
    public boolean apply(final EntityInstance entityInstance) {
        final Entity entity = entityInstance.getSpawnedEntity();
        final float yawFrom = entity.getYaw();
        final float pitchFrom = entity.getPitch();
        final float yawTo = entityInstance.getSpawnLocationConfig().getYaw();
        final float pitchTo = entityInstance.getSpawnLocationConfig().getPitch();
        final float yawDelta = Location.normalizeYaw(yawTo - yawFrom);
        if (yawDelta != 0f || pitchFrom != pitchTo) {
            entity.setRotation(yawFrom + 0.5f * yawDelta, 0.5f * (pitchFrom + pitchTo));
        }
        if (entity instanceof LivingEntity living) {
            final float bodyYaw = living.getBodyYaw();
            final float bodyDelta = Location.normalizeYaw(yawTo - bodyYaw);
            if (bodyDelta != 0f) living.setBodyYaw(bodyYaw + 0.5f * bodyDelta);
        }
        return true;
    }
}
