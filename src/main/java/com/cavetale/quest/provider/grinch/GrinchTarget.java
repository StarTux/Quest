package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.World;

/** Map points an objective can accept and guide its player toward. */
interface GrinchTarget {
    List<Vec3i> getPoints();

    default Location location(final World world, final Vec3i point) {
        return point.toCenterLocation(world);
    }
}
