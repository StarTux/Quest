package com.cavetale.quest.filter;

import lombok.Data;
import lombok.experimental.Accessors;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Facts supplied by the event handler. Each field is optional and independent. */
@Data
@Accessors(fluent = true, chain = true)
public final class QuestFilterInput {
    private Player player;
    private Entity entity;
    private Block block;
    private ItemStack itemStack;
}
