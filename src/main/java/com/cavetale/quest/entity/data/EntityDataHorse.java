package com.cavetale.quest.entity.data;

import java.util.UUID;
import lombok.Data;
import lombok.experimental.Accessors;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.inventory.ItemStack;

/** Configure a regular horse at spawn. Omitted settings keep their spawn values. */
@Data
@Accessors(fluent = true, chain = true)
public final class EntityDataHorse implements EntityData {
    private Horse.Color color;
    private Horse.Style style;
    private ItemStack saddle;
    private ItemStack armor;
    private AnimalTamer owner;
    private Boolean tamed;
    private Integer maxDomestication;
    private Integer domestication;
    private Double jumpStrength;
    private Integer age;
    private Boolean ageLock;
    private Integer loveModeTicks;
    private UUID breedCause;
    private Boolean eating;
    private Boolean eatingGrass;
    private Boolean rearing;

    @Override
    public boolean apply(final Entity entity) {
        if (!(entity instanceof Horse horse)) return false;
        if (color != null) horse.setColor(color);
        if (style != null) horse.setStyle(style);
        if (saddle != null) horse.getInventory().setSaddle(saddle);
        if (armor != null) horse.getInventory().setArmor(armor);
        if (owner != null) horse.setOwner(owner);
        if (tamed != null) horse.setTamed(tamed);
        if (maxDomestication != null) horse.setMaxDomestication(maxDomestication);
        if (domestication != null) horse.setDomestication(domestication);
        if (jumpStrength != null) horse.setJumpStrength(jumpStrength);
        if (age != null) horse.setAge(age);
        if (ageLock != null) horse.setAgeLock(ageLock);
        if (loveModeTicks != null) horse.setLoveModeTicks(loveModeTicks);
        if (breedCause != null) horse.setBreedCause(breedCause);
        if (eating != null) horse.setEating(eating);
        if (eatingGrass != null) horse.setEatingGrass(eatingGrass);
        if (rearing != null) horse.setRearing(rearing);
        return true;
    }
}
