package com.cavetale.quest.entity.data;

import lombok.Data;
import lombok.experimental.Accessors;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

/** Apply the configured items to a living entity's equipment slots. */
@Data
@Accessors(fluent = true, chain = true)
public final class EntityDataEquipment implements EntityData {
    private ItemStack hand;
    private ItemStack offHand;
    private ItemStack head;
    private ItemStack chest;
    private ItemStack legs;
    private ItemStack feet;

    @Override
    public boolean apply(final Entity entity) {
        if (!(entity instanceof LivingEntity living)) return false;
        final EntityEquipment equipment = living.getEquipment();
        if (equipment == null) return false;
        if (hand != null) equipment.setItemInMainHand(hand);
        if (offHand != null) equipment.setItemInOffHand(offHand);
        if (head != null) equipment.setHelmet(head);
        if (chest != null) equipment.setChestplate(chest);
        if (legs != null) equipment.setLeggings(legs);
        if (feet != null) equipment.setBoots(feet);
        return true;
    }
}
