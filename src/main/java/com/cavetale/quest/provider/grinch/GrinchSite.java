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

    PUMPKINS,
    STOCKINGS,
    COCOA,
    DECORATIONS,
    ICE,
    GIFTS,
    TREE_LEVER,
    SNOW_LAYERS,

    // TODO Set the air blocks where quest supplies should float. Each point is an alternative source for the same pickup.

    SHEARS_PICKUP,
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
