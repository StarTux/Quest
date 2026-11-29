package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.data.EntityData;
import com.cavetale.quest.entity.data.EntityDataScale;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Wolf;

/** December 2026 map bindings. Empty sites keep their days out of automatic serving. */
@Getter
enum GrinchSite {
    GRINCH("Grinch", EntityType.MANNEQUIN, Vec3i.of(152, 161, 396)),
    MAX("Max", EntityType.WOLF, Vec3i.of(151, 161, 398)),
    CINDY("Cindy Lou Who", EntityType.MANNEQUIN, Vec3i.of(332, 64, 338)),
    KIDS("Sledding Who-kid", EntityType.MANNEQUIN,
         List.of(
             new GrinchSled.Course(
                 Vec3i.of(199, 139, 445),
                 -75f,
                 new Cuboid(182, 96, 391, 258, 156, 481),
                 EntityType.POPLAR_BOAT
             ),
             new GrinchSled.Course(
                 Vec3i.of(196, 141, 436),
                 -120f,
                 new Cuboid(182, 96, 391, 258, 156, 481),
                 EntityType.CHERRY_BOAT
             ),
             new GrinchSled.Course(
                 Vec3i.of(197, 140, 440),
                 -88,
                 new Cuboid(182, 96, 391, 258, 156, 481),
                 EntityType.ACACIA_BOAT
             )
         )
    ),
    DRINKERS("Who Cocoa Drinker", EntityType.MANNEQUIN, Vec3i.of(211, 99, 267)),
    SKATERS("Who Skater", EntityType.MANNEQUIN),
    GIFT_SHOPKEEPER("Gift Shopkeeper", EntityType.MANNEQUIN),
    STATIONERY_SHOPKEEPER("Stationery Shopkeeper", EntityType.MANNEQUIN),
    OLD_LADY_1("Old Lady 1", EntityType.MANNEQUIN),
    OLD_LADY_2("Old Lady 2", EntityType.MANNEQUIN),
    OLD_LADY_3("Old Lady 3", EntityType.MANNEQUIN),
    FISHERMAN("Who Fisherman", EntityType.MANNEQUIN),
    GOATS("Mountain Goat", EntityType.GOAT),
    NEIGHBOURS("Who Neighbour", EntityType.MANNEQUIN),
    MAYOR("Mayor", EntityType.MANNEQUIN),
    CAROLERS("Who Caroler", EntityType.MANNEQUIN),
    POSTMASTER("Postmaster", EntityType.MANNEQUIN),
    REINDEER("Reindeer", EntityType.HORSE),
    // TODO Add the exact interactive blocks with Vec3i.of(x, y, z). List each intended target once.
    // ICE points are landing tiles, JUKEBOX is the carolers' record player, and SLED is the kids' pickup spot.
    // MINIGAMES points identify the individual games and double as their HUD destinations.
    PUMPKINS, STOCKINGS, COCOA, DECORATIONS, ICE, GIFTS, TREE_LEVER, SNOW_LAYERS,
    LAIR_FOOD, DOORSTEP, JUKEBOX, MAIL, SACK, SLED, TWINE, MINIGAMES;

    private final String displayName;
    private final EntityType entityType;
    private final List<Vec3i> points;
    private List<GrinchSled.Course> courses = List.of();
    private final Map<Vec3i, EntityInstance> npcs = new HashMap<>();
    private String defaultDialogue;
    private String texture;
    private float yaw;
    private double ascent;
    private List<EntityData> entityData;

    GrinchSite(final Vec3i... points) {
        this(null, null, points);
    }

    GrinchSite(final String displayName, final EntityType entityType, final Vec3i... points) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.points = List.of(points);
    }

    GrinchSite(final String name, final EntityType type, final List<GrinchSled.Course> courses) {
        this(name, type, courses.stream().map(GrinchSled.Course::start).toArray(Vec3i[]::new));
        if (points.stream().distinct().count() != points.size()) throw new IllegalArgumentException("Duplicate sled start");
        this.courses = List.copyOf(courses);
    }

    static {
        GRINCH.defaultDialogue = "I put up a sign that said KEEP OUT. Someone hung a wreath on it.";
        MAX.defaultDialogue = "Wroof! Wroof!";
        CINDY.defaultDialogue = "Do you think the Grinch can see our Christmas lights from his window?";
        KIDS.defaultDialogue = "Last one down the mountain has to drag the sled back up!";
        DRINKERS.defaultDialogue = "Hold your mug with both hands. That way the cocoa warms your mittens too.";
        SKATERS.defaultDialogue = "See that wobbly figure eight? That one's mine.";
        GIFT_SHOPKEEPER.defaultDialogue = "If it rattles, tuck a little tissue paper in the box. Keep them guessing!";
        STATIONERY_SHOPKEEPER.defaultDialogue = "Try the silver ink on blue paper. It looks like frost on a window.";
        OLD_LADY_1.defaultDialogue = "Come sit by the fire, dear. Hold this skein while I wind it?";
        OLD_LADY_2.defaultDialogue = "One red stitch, one green stitch... oh, bother, I've knit my sleeve into it again.";
        OLD_LADY_3.defaultDialogue = "Every snowflake on this scarf is different. You can check if you've got all afternoon.";
        FISHERMAN.defaultDialogue = "There's room on the pier. Mind the loose board by my bucket.";
        GOATS.defaultDialogue = "Maa-aa!";
        NEIGHBOURS.defaultDialogue = "We take turns shovelling the path. Whichever of us wakes up first gets the easy half.";
        MAYOR.defaultDialogue = "Does my hair look all right? They're taking the town portrait today.";
        CAROLERS.defaultDialogue = "Give us a note to start on. Last time we began so high only Max could hear the last verse.";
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

        KIDS.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjA2ZTJhMjcwMmZiMzM1OWY4YTZiYjA3YmE3Yzk5MzFiOTU2Y2ZjODc1MWUyYzc1ODFhZjhkMmE1MmNiZTY3OSJ9fX0=";
        KIDS.entityData = List.of(new EntityDataScale(0.8));

        DRINKERS.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2MxZDZkMjU5NmZmZjEyMDYxOTAwNzVjMTJmMTQ1NDhlMTVmMjVkNjU1YmYwMjRkZTE3N2RiZmM1NDhiNzkzOCJ9fX0=";
        DRINKERS.yaw = -118f;
    }
}
