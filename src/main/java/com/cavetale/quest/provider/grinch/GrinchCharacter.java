package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec3i;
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
    GRINCH("Grinch", EntityType.MANNEQUIN, Vec3i.of(152, 161, 396)),
    MAX("Max", EntityType.WOLF, Vec3i.of(151, 161, 398)),
    CINDY("Cindy Lou Who", EntityType.MANNEQUIN, Vec3i.of(332, 64, 338)),
    KID_1("Sledding Who-kid", EntityType.MANNEQUIN, new GrinchSled.Course(
        Vec3i.of(199, 139, 445), -75f, new Cuboid(182, 96, 391, 258, 156, 481), EntityType.POPLAR_BOAT)),
    KID_2("Sledding Who-kid", EntityType.MANNEQUIN, new GrinchSled.Course(
        Vec3i.of(196, 141, 436), -120f, new Cuboid(182, 96, 391, 258, 156, 481), EntityType.CHERRY_BOAT)),
    KID_3("Sledding Who-kid", EntityType.MANNEQUIN, new GrinchSled.Course(
        Vec3i.of(197, 140, 440), -88, new Cuboid(182, 96, 391, 258, 156, 481), EntityType.ACACIA_BOAT)),
    COCOA_DRINKER("Who Cocoa Drinker", EntityType.MANNEQUIN, Vec3i.of(211, 99, 267)),
    SKATER("Who Skater", EntityType.MANNEQUIN),
    GIFT_SHOPKEEPER("Gift Shopkeeper", EntityType.MANNEQUIN),
    STATIONERY_SHOPKEEPER("Stationery Shopkeeper", EntityType.MANNEQUIN),
    OLD_LADY_1("Old Lady 1", EntityType.MANNEQUIN),
    OLD_LADY_2("Old Lady 2", EntityType.MANNEQUIN),
    OLD_LADY_3("Old Lady 3", EntityType.MANNEQUIN),
    FISHERMAN("Who Fisherman", EntityType.MANNEQUIN),
    MOUNTAIN_GOAT("Mountain Goat", EntityType.GOAT),
    NEIGHBOUR("Who Neighbour", EntityType.MANNEQUIN),
    MAYOR("Mayor", EntityType.MANNEQUIN),
    CAROLER("Who Caroler", EntityType.MANNEQUIN),
    POSTMASTER("Postmaster", EntityType.MANNEQUIN),
    REINDEER("Reindeer", EntityType.HORSE);

    private final String displayName;
    private final EntityType entityType;
    private final Vec3i spawnPoint;
    private final GrinchSled.Course course;
    @Setter private EntityInstance npc;
    private String defaultDialogue;
    private String texture;
    private float yaw;
    private double ascent;
    private List<EntityData> entityData;

    GrinchCharacter(final String name, final EntityType type) {
        this(name, type, null, null);
    }

    GrinchCharacter(final String name, final EntityType type, final Vec3i point) {
        this(name, type, point, null);
    }

    GrinchCharacter(final String name, final EntityType type, final GrinchSled.Course course) {
        this(name, type, course.start(), course);
        yaw = course.downhillYaw();
    }

    private GrinchCharacter(final String name, final EntityType type, final Vec3i point, final GrinchSled.Course course) {
        this.displayName = name;
        this.entityType = type;
        this.spawnPoint = point;
        this.course = course;
    }

    @Override
    public List<Vec3i> getPoints() {
        return spawnPoint == null ? List.of() : List.of(spawnPoint);
    }

    @Override
    public Location location(final World world, final Vec3i point) {
        return npc != null && npc.isSpawned() ? npc.getSpawnedEntity().getLocation() : point.toCenterLocation(world);
    }

    static {
        GRINCH.defaultDialogue = "I put up a sign that said KEEP OUT. Someone hung a wreath on it.";
        MAX.defaultDialogue = "Wroof! Wroof!";
        CINDY.defaultDialogue = "Do you think the Grinch can see our Christmas lights from his window?";
        KID_1.defaultDialogue = "Last one down the mountain has to drag the sled back up!";
        KID_2.defaultDialogue = KID_1.defaultDialogue;
        KID_3.defaultDialogue = KID_1.defaultDialogue;
        COCOA_DRINKER.defaultDialogue = "Hold your mug with both hands. That way the cocoa warms your mittens too.";
        SKATER.defaultDialogue = "See that wobbly figure eight? That one's mine.";
        GIFT_SHOPKEEPER.defaultDialogue = "If it rattles, tuck a little tissue paper in the box. Keep them guessing!";
        STATIONERY_SHOPKEEPER.defaultDialogue = "Try the silver ink on blue paper. It looks like frost on a window.";
        OLD_LADY_1.defaultDialogue = "Come sit by the fire, dear. Hold this skein while I wind it?";
        OLD_LADY_2.defaultDialogue = "One red stitch, one green stitch... oh, bother, I've knit my sleeve into it again.";
        OLD_LADY_3.defaultDialogue = "Every snowflake on this scarf is different. You can check if you've got all afternoon.";
        FISHERMAN.defaultDialogue = "There's room on the pier. Mind the loose board by my bucket.";
        MOUNTAIN_GOAT.defaultDialogue = "Maa-aa!";
        NEIGHBOUR.defaultDialogue = "We take turns shovelling the path. Whichever of us wakes up first gets the easy half.";
        MAYOR.defaultDialogue = "Does my hair look all right? They're taking the town portrait today.";
        CAROLER.defaultDialogue = "Give us a note to start on. Last time we began so high only Max could hear the last verse.";
        POSTMASTER.defaultDialogue = "Another letter addressed to 'the house with the wreath'. That narrows it down to all of Whoville.";
        REINDEER.defaultDialogue = "*snorts and paws at the snow*";

        GRINCH.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzJhYzdjMjhiZDBkMDQyMjM4MzlhN2Q3YzM4MzQ0Y2Y1YTU0NGZhMTY0M2M1YTUxZjllODQ2MDQ2NThjNjcifX19";
        GRINCH.yaw = 116f;
        GRINCH.entityData = List.of(new EntityDataScale(1.25));
        MAX.yaw = 143f;
        MAX.ascent = 0.5;
        MAX.entityData = List.of(
            (EntityData) entity -> {
                if (!(entity instanceof Wolf wolf)) return false;
                wolf.setSitting(true);
                wolf.setSilent(true);
                wolf.setVariant(Wolf.Variant.WOODS);
                return true;
            }
        );
        CINDY.yaw = 180f;
        CINDY.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGU1MGVjMTdhYjg0MTZmODEyMjEyMDk1ZjY4M2JiMzkwZDY5MmIyNTE2OGQ1OTIwYWVkM2Y5MWFkYjgwNGM3YiJ9fX0=";
        CINDY.entityData = List.of(new EntityDataScale(0.85));

        KID_1.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjA2ZTJhMjcwMmZiMzM1OWY4YTZiYjA3YmE3Yzk5MzFiOTU2Y2ZjODc1MWUyYzc1ODFhZjhkMmE1MmNiZTY3OSJ9fX0=";
        KID_2.texture = KID_1.texture;
        KID_3.texture = KID_1.texture;
        KID_1.entityData = List.of(new EntityDataScale(0.8));
        KID_2.entityData = KID_1.entityData;
        KID_3.entityData = KID_1.entityData;

        COCOA_DRINKER.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2MxZDZkMjU5NmZmZjEyMDYxOTAwNzVjMTJmMTQ1NDhlMTVmMjVkNjU1YmYwMjRkZTE3N2RiZmM1NDhiNzkzOCJ9fX0=";
        COCOA_DRINKER.yaw = -118f;
    }
}
