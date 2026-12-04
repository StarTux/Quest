package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.session.PlayerQuest;
import java.util.List;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.block.Block;

/** Count distinct block positions of the configured materials in the event world. */
final class GrinchMaterialBlockObjective extends GrinchObjective {
    private final org.bukkit.event.block.Action clickAction;
    private final Set<Material> materials;

    GrinchMaterialBlockObjective(final String title, final int amount,
                                 final org.bukkit.event.block.Action clickAction, final Material... materials) {
        super(title, Action.BLOCK, List.of(), amount);
        this.clickAction = clickAction;
        this.materials = Set.of(materials);
    }

    /** Point the quest arrow at the center of this block. */
    GrinchMaterialBlockObjective goal(final Vec3i point) {
        setCustomData(ArrowTarget.class, point == null ? null : run -> point.toCenterLocation(run.getPlayer().getWorld()));
        return this;
    }

    boolean creditBlock(final PlayerQuest run, final org.bukkit.event.block.Action action, final Block block) {
        if (action != clickAction || !materials.contains(block.getType())) return false;
        return credit(run, block.getX() + "," + block.getY() + "," + block.getZ());
    }
}
