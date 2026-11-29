package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.data.EntityData;
import com.cavetale.quest.entity.data.EntityDataScale;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Wolf;

/** Each character has one spawn point. Supply the missing placements as the map is built. */
@Getter
enum GrinchCharacter implements GrinchTarget {
    GRINCH(
        "Grinch",
        EntityType.MANNEQUIN,
        152.5, 161, 396.5, 116f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzJhYzdjMjhiZDBkMDQyMjM4MzlhN2Q3YzM4MzQ0Y2Y1YTU0NGZhMTY0M2M1YTUxZjllODQ2MDQ2NThjNjcifX19",
        "I put up a sign that said KEEP OUT. Someone hung a wreath on it.",
        null,
        new EntityDataScale(1.25)
    ),

    MAX(
        "Max",
        EntityType.WOLF,
        151.5, 161.5, 398.5, 143f,
        null,
        "Wroof! Wroof!",
        null,
        entity -> {
            if (!(entity instanceof Wolf wolf)) return false;
            wolf.setSitting(true);
            wolf.setSilent(true);
            wolf.setVariant(Wolf.Variant.WOODS);
            return true;
        }
    ),

    CINDY(
        "Cindy Lou Who",
        EntityType.MANNEQUIN,
        332.5, 64, 338.5, 180f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGU1MGVjMTdhYjg0MTZmODEyMjEyMDk1ZjY4M2JiMzkwZDY5MmIyNTE2OGQ1OTIwYWVkM2Y5MWFkYjgwNGM3YiJ9fX0=",
        "Do you think the Grinch can see our Christmas lights from his window?",
        null,
        new EntityDataScale(0.85)
    ),

    KID_1(
        "Sledding Who-kid",
        EntityType.MANNEQUIN,
        199.5, 139, 445.5, -75f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjVjNTU1NWYwMzRiOWJkMzA5ZDcyOTAzYmU4ODU4YzgwMDM2NmFhZmJjZTg1ODU1MmRlNTQzNWI4ZTk2NjdjNCJ9fX0=",
        "Last one down the mountain has to drag the sled back up!",
        new GrinchSled.Course(new Cuboid(182, 96, 391, 258, 156, 481), EntityType.POPLAR_BOAT),
        new EntityDataScale(0.8)
    ),

    KID_2(
        "Sledding Who-kid",
        EntityType.MANNEQUIN,
        196.5, 141, 436.5, -120f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjA2ZTJhMjcwMmZiMzM1OWY4YTZiYjA3YmE3Yzk5MzFiOTU2Y2ZjODc1MWUyYzc1ODFhZjhkMmE1MmNiZTY3OSJ9fX0=",
        "Last one down the mountain has to drag the sled back up!",
        new GrinchSled.Course(new Cuboid(182, 96, 391, 258, 156, 481), EntityType.CHERRY_BOAT),
        new EntityDataScale(0.8)
    ),

    KID_3(
        "Sledding Who-kid",
        EntityType.MANNEQUIN,
        197.5, 140, 440.5, -88f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzI5NDAxMTdjN2EzNWNhZWMyNGVlZjAwZGE3NjFiNWMxMTQ4MWQxNzZkZjU3MTgwMjAzZmI0NGI0ZDMyMWFiMSJ9fX0=",
        "Last one down the mountain has to drag the sled back up!",
        new GrinchSled.Course(new Cuboid(182, 96, 391, 258, 156, 481), EntityType.ACACIA_BOAT),
        new EntityDataScale(0.8)
    ),

    COCOA_DRINKER(
        "Who Cocoa Drinker",
        EntityType.MANNEQUIN,
        211.5, 99, 267.5, -118f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2MxZDZkMjU5NmZmZjEyMDYxOTAwNzVjMTJmMTQ1NDhlMTVmMjVkNjU1YmYwMjRkZTE3N2RiZmM1NDhiNzkzOCJ9fX0=",
        "Hold your mug with both hands. That way the cocoa warms your mittens too.",
        null
    ),

    SKATER(
        "Who Skater",
        EntityType.MANNEQUIN,
        "See that wobbly figure eight? That one's mine."
    ),

    GIFT_SHOPKEEPER(
        "Gift Shopkeeper",
        EntityType.MANNEQUIN,
        "If it rattles, tuck a little tissue paper in the box. Keep them guessing!"
    ),

    STATIONERY_SHOPKEEPER(
        "Stationery Shopkeeper",
        EntityType.MANNEQUIN,
        "Try the silver ink on blue paper. It looks like frost on a window."
    ),

    OLD_LADY_1(
        "Old Lady 1",
        EntityType.MANNEQUIN,
        "Come sit by the fire, dear. Hold this skein while I wind it?"
    ),

    OLD_LADY_2(
        "Old Lady 2",
        EntityType.MANNEQUIN,
        "One red stitch, one green stitch... oh, bother, I've knit my sleeve into it again."
    ),

    OLD_LADY_3(
        "Old Lady 3",
        EntityType.MANNEQUIN,
        "Every snowflake on this scarf is different. You can check if you've got all afternoon."
    ),

    FISHERMAN(
        "Who Fisherman",
        EntityType.MANNEQUIN,
        "There's room on the pier. Mind the loose board by my bucket."
    ),

    MOUNTAIN_GOAT(
        "Mountain Goat",
        EntityType.GOAT,
        "Maa-aa!"
    ),

    NEIGHBOUR(
        "Who Neighbour",
        EntityType.MANNEQUIN,
        "We take turns shovelling the path. Whichever of us wakes up first gets the easy half."
    ),

    MAYOR(
        "Mayor",
        EntityType.MANNEQUIN,
        "Does my hair look all right? They're taking the town portrait today."
    ),

    CAROLER(
        "Who Caroler",
        EntityType.MANNEQUIN,
        "Give us a note to start on. Last time we began so high only Max could hear the last verse."
    ),

    POSTMASTER(
        "Postmaster",
        EntityType.MANNEQUIN,
        "Another letter addressed to 'the house with the wreath'. That narrows it down to all of Whoville."
    ),

    REINDEER(
        "Reindeer",
        EntityType.HORSE,
        "*snorts and paws at the snow*"
    ),

    ;

    private final String displayName;
    private final EntityType entityType;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final String texture;
    private final String defaultDialogue;
    private final GrinchSled.Course course;
    private final List<EntityData> entityData;
    @Setter private EntityInstance npc;

    /** Unplaced character, pending map coordinates. */
    GrinchCharacter(final String name, final EntityType type, final String dialogue) {
        this(name, type, Double.NaN, Double.NaN, Double.NaN, 0f, null, dialogue, null);
    }

    GrinchCharacter(final String name, final EntityType type,
                    final double x, final double y, final double z, final float yaw,
                    final String texture, final String dialogue, final GrinchSled.Course course,
                    final EntityData... entityData) {
        this.displayName = name;
        this.entityType = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.texture = texture;
        this.defaultDialogue = dialogue;
        this.course = course;
        this.entityData = List.of(entityData);
        if (course != null && !course.bounds().contains(spawnLocation(null))) {
            throw new IllegalArgumentException("Sled start outside course: " + name);
        }
    }

    @Override
    public int targetCount() {
        return Double.isNaN(x) ? 0 : 1;
    }

    Location spawnLocation(final World world) {
        return new Location(world, x, y, z, yaw, 0f);
    }

    @Override
    public Location location(final World world, final int index) {
        return npc != null && npc.isSpawned() ? npc.getSpawnedEntity().getLocation() : spawnLocation(world);
    }

    @Override
    public String progressKey(final int index) {
        return name();
    }
}
