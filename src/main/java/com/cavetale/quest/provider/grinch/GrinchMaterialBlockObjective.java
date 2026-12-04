package com.cavetale.quest.provider.grinch;

import com.cavetale.quest.session.PlayerQuest;
import java.util.List;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.block.Block;

/** Count distinct block positions of the configured materials in the event world. */
final class GrinchMaterialBlockObjective extends GrinchObjective {
    private final Set<Material> materials;

    GrinchMaterialBlockObjective(final String title, final int amount, final Material... materials) {
        super(title, Action.BLOCK, List.of(), amount);
        this.materials = Set.of(materials);
    }

    boolean creditBlock(final PlayerQuest run, final Block block) {
        if (!materials.contains(block.getType())) return false;
        return credit(run, block.getX() + "," + block.getY() + "," + block.getZ());
    }
}
