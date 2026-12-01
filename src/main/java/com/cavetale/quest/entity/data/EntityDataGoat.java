package com.cavetale.quest.entity.data;

import lombok.Data;
import lombok.experimental.Accessors;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Goat;

/** Configure the screaming variant and either horn independently. */
@Data
@Accessors(fluent = true, chain = true)
public final class EntityDataGoat implements EntityData {
    private Boolean screaming;
    private Boolean leftHorn;
    private Boolean rightHorn;

    @Override
    public boolean apply(final Entity entity) {
        if (!(entity instanceof Goat goat)) return false;
        if (screaming != null) goat.setScreaming(screaming);
        if (leftHorn != null) goat.setLeftHorn(leftHorn);
        if (rightHorn != null) goat.setRightHorn(rightHorn);
        return true;
    }
}
