package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec3i;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.World;

/** Fixed map locations for block interactions and pickups. */
@Getter
enum GrinchSite implements GrinchTarget {

    PUMPKINS(
        Vec3i.of(254, 71, 322),
        Vec3i.of(148, 67, 252),
        Vec3i.of(391, 67, 243),
        Vec3i.of(270, 114, 255)
    ),
    STOCKINGS_COAL(
        Vec3i.of(246, 83, 204),
        Vec3i.of(246, 83, 206)
    ),
    STOCKINGS_BANANA(295, 90, 266),
    STOCKINGS_MOREL(296, 90, 266),
    COCOA(218, 100, 264),
    GIFTS(
        Vec3i.of(345, 63, 250),
        Vec3i.of(192, 64, 286)
    ),
    TREE_LEVER(252, 137, 299),
    SNOWFLAKES(
        Vec3i.of(367, 66, 328),
        Vec3i.of(351, 71, 332),
        Vec3i.of(327, 66, 312),
        Vec3i.of(292, 64, 333),
        Vec3i.of(278, 71, 380)
    ),

    SNOWBALL_PICKUP(
        Vec3i.of(179, 152, 423),
        Vec3i.of(180, 145, 445),
        Vec3i.of(168, 159, 435)
    ),
    SHEARS_PICKUP(136, 155, 400),
    COAL_PICKUP(
        Vec3i.of(138, 155, 406),
        Vec3i.of(126, 156, 398)
    ),
    BANANA_PICKUP(232, 122, 276),
    MOREL_PICKUP(265, 72, 196),
    WART_PICKUP(309, 73, 227),
    MACE_PICKUP(132, 160, 406),
    PEBBLE_PICKUP(
        Vec3i.of(287, 64, 332),
        Vec3i.of(320, 64, 362),
        Vec3i.of(344, 64, 353),
        Vec3i.of(356, 63, 301),
        Vec3i.of(378, 64, 288)
    ),
    ROD_PICKUP(131, 159, 403),
    RECORD_PICKUP(137, 160, 400),
    NOTICE_PICKUP(
        Vec3i.of(131, 160, 406),
        Vec3i.of(130, 160, 401),
        Vec3i.of(141, 160, 404)
    ),
    LAIR_FOOD(
        Vec3i.of(142, 160, 403),
        Vec3i.of(129, 160, 406),
        Vec3i.of(135, 156, 408)
    ),
    DOORSTEP(143, 159, 399),
    JUKEBOX(337, 65, 288),
    MAIL(new Cuboid(314, 64, 279, 308, 66, 279)),
    SACK_PICKUP(334, 63, 281),
    SLED_PICKUP(194, 142, 440),
    TWINE_PICKUP(211, 101, 250),
    PRESENT_PICKUP(
        Vec3i.of(265, 137, 263),
        Vec3i.of(237, 120, 279),
        Vec3i.of(272, 109, 236),
        Vec3i.of(216, 99, 263),
        Vec3i.of(252, 93, 289),
        Vec3i.of(219, 79, 208),
        Vec3i.of(216, 71, 304)
    ),
    ORNAMENT_PICKUP(
        Vec3i.of(244, 148, 280),
        Vec3i.of(238, 146, 286),
        Vec3i.of(240, 147, 301),
        Vec3i.of(245, 149, 306),
        Vec3i.of(260, 158, 298),
        Vec3i.of(252, 190, 292)
    ),

    ;

    /** Each area is one target. A click on any block within it counts. */
    private final List<Cuboid> areas;

    GrinchSite(final Vec3i... points) {
        this.areas = Arrays.stream(points).map(Cuboid::of).toList();
    }

    GrinchSite(final int x, final int y, final int z) {
        this.areas = List.of(Cuboid.of(x, y, z));
    }

    /** The corners of each area are inclusive and may be given in any order. */
    GrinchSite(final Cuboid first, final Cuboid... more) {
        this.areas = Stream.concat(Stream.of(first), Arrays.stream(more))
            .map(area -> Cuboid.containing(area.getMin(), area.getMax()))
            .toList();
    }

    /** Find the area containing this block position, or -1. */
    int indexOf(final Vec3i point) {
        for (int i = 0; i < areas.size(); i += 1) {
            if (areas.get(i).contains(point)) return i;
        }
        return -1;
    }

    @Override
    public int targetCount() {
        return areas.size();
    }

    @Override
    public Location location(final World world, final int index) {
        return areas.get(index).getCenterExact().toLocation(world);
    }

    @Override
    public String progressKey(final int index) {
        final Vec3i point = areas.get(index).getMin();
        return point.x + "," + point.y + "," + point.z;
    }
}
