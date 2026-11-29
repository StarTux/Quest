package com.cavetale.quest.provider.grinch;

import org.bukkit.Location;
import org.bukkit.World;

/** Destinations an objective can guide its player toward and credit individually. */
interface GrinchTarget {
    int targetCount();

    Location location(World world, int index);

    String progressKey(int index);
}
