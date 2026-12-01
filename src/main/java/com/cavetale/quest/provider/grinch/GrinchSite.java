package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import java.util.List;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.World;

/** Fixed map locations for block interactions and pickups. */
@Getter
enum GrinchSite implements GrinchTarget {

    // TODO Add the exact interactive blocks with Vec3i.of(x, y, z). List each intended target once.
    // ICE points are clickable rink tiles, JUKEBOX is the carolers' record player, and SLED is the kids' pickup spot.
    // MINIGAMES points identify the individual games and double as their HUD destinations.

    PUMPKINS(
        Vec3i.of(254, 71, 322),
        Vec3i.of(148, 67, 252),
        Vec3i.of(391, 67, 243),
        Vec3i.of(270, 114, 255)
    ),
    STOCKINGS,
    COCOA,
    DECORATIONS,
    ICE,
    GIFTS,
    TREE_LEVER,
    SNOW_LAYERS,

    // TODO Set the air blocks where quest supplies should float. Players must collect the item at every listed point.

    SNOWBALL_PICKUP(
        Vec3i.of(179, 152, 423),
        Vec3i.of(180, 145, 445),
        Vec3i.of(168, 159, 435)
    ),
    SHEARS_PICKUP(Vec3i.of(136, 155, 400)),
    COAL_PICKUP,
    BANANA_PICKUP,
    MOREL_PICKUP,
    WART_PICKUP,
    MACE_PICKUP,
    PEBBLE_PICKUP,
    ROD_PICKUP,
    RECORD_PICKUP,
    NOTICE_PICKUP,
    LAIR_FOOD,
    DOORSTEP,
    JUKEBOX,
    MAIL,
    SACK,
    SLED,
    TWINE,
    MINIGAMES,

    ;

    private final List<Vec3i> points;

    GrinchSite(final Vec3i... points) {
        this.points = List.of(points);
    }

    @Override
    public int targetCount() {
        return points.size();
    }

    @Override
    public Location location(final World world, final int index) {
        return points.get(index).toCenterLocation(world);
    }

    @Override
    public String progressKey(final int index) {
        final Vec3i point = points.get(index);
        return point.x + "," + point.y + "," + point.z;
    }
}
