package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import java.util.List;
import lombok.Getter;
import org.bukkit.entity.EntityType;

/** December 2026 map bindings. Empty sites keep their days out of automatic serving. */
@Getter
enum GrinchSite {
    // TODO Add NPC spawn blocks after the name/type, e.g. GRINCH("Grinch", EntityType.MANNEQUIN, Vec3i.of(x, y, z)).
    GRINCH("Grinch", EntityType.MANNEQUIN, Vec3i.of(152, 161, 396)),
    MAX("Max", EntityType.WOLF),
    CINDY("Cindy Lou Who", EntityType.MANNEQUIN),
    KIDS("Sledding Who-kid", EntityType.MANNEQUIN),
    DRINKERS("Who Cocoa Drinker", EntityType.MANNEQUIN),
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
    private String texture;
    private float yaw;
    private float pitch;

    GrinchSite(final Vec3i... points) {
        this(null, null, points);
    }

    GrinchSite(final String displayName, final EntityType entityType, final Vec3i... points) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.points = List.of(points);
    }

    static {
        GRINCH.texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzJhYzdjMjhiZDBkMDQyMjM4MzlhN2Q3YzM4MzQ0Y2Y1YTU0NGZhMTY0M2M1YTUxZjllODQ2MDQ2NThjNjcifX19";
        GRINCH.yaw = 116f;
    }
}
