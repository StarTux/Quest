package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import java.util.List;

final class GrinchVillagers {
    // One villager per point. Use the air block where their feet should be.
    static final List<Vec3i> SPAWN_POINTS = List.of(

        // Descending:
        Vec3i.of(254, 118, 288), // Under xmas tree stilts
        Vec3i.of(289, 112, 255), // Topmost east
        Vec3i.of(279, 109, 230), // Topmost south east
        Vec3i.of(253, 106, 218), // Topmost north
        Vec3i.of(227, 103, 227), // Topmost north west
        Vec3i.of(217, 100, 255), // Cocoa
        Vec3i.of(223, 96, 291),
        Vec3i.of(288, 90, 289), // south east
        Vec3i.of(304, 87, 256), // east
        Vec3i.of(287, 84, 217),
        Vec3i.of(252, 81, 216),
        Vec3i.of(204, 77, 224),
        Vec3i.of(199, 75, 256),
        Vec3i.of(209, 72, 294),
        Vec3i.of(252, 69, 315),
        Vec3i.of(294, 66, 303),
        Vec3i.of(321, 64, 254),

        Vec3i.of(243, 137, 267), // Near mayor
        Vec3i.of(264, 137, 269) // Near mayor
    );

    static final List<String> SKINS = List.of(
        // Minecraft-Heads.com public catalog via https://github.com/Random-MC/MinecraftHeads
        // Boy with Christmas Lights
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmY5ZThkYmU3YWExN2Y5ZWI2NTBlZWNlOWNhZjcyOTFhZTJlODJhNzZmNmYxZTQ1ZjBlM2FiZmMyN2M0NzE0MyJ9fX0",
        // Boy with Christmas Lights
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmNlYTI3MGE2ZDhmZTM5ZmQxM2YwNTc1YzhlY2FhM2VlNTg5MWVmOGQyZjg3YzUyM2QxYjU4OGY2NzRhMGY2YiIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Christmas Girl
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTliNDA1ODJjNjBiYTU4ZDcwZTI0ZDUxMTQyZjRlZjgxZmI0YmUxYmUwZTk0MmUwNjlkYTRlMmY0ZGE3MDMxNyJ9fX0",
        // Christmas Girl
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTgwNGJhNjc3MDZjYTc5YzlmZTM4ODkxODI5NGMwNDY4ZjY3NWM3MmVlMmU2NjYyYWY3YzU4ZDhiYThhYzY4YSIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Christmas Woman
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjY4ZWMxNDcyODRhZDI2N2MzZTQ3ODdjM2FiNTNmZjM4OTQzMTFiOTQ5ZWMwNzYzYmMzOTZmZTBkNmE4NjVlZSIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Christmas Woman
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmY2YTUzMzc0ZGEwOTk3ZjZjN2JiOWFjODFjNGY3ZDhhMjY4NzYzNDBkNjY2N2VmYTAyZDRjODFkM2E0OGFkZSIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Christmas Woman
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODgwNTc3NTgzODVlNGQ0NDg5YjAyNWQ3YjRlZjEyNWU2YTlhODgzNWQyMjdhNDhiY2Q4NTNjNjVkMzhhODQ0NyIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Festive Woman
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWJkYjMxZGU0OTdkOWE5ZjBmM2FmMmFlMDVmMTgyYjkyZGVhYTk1ZmViY2MxNWJkNTYzOTNkZmRiNTE1YjUxMyIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Girl with Wreath
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODlmODdlNjBkYWI2NjJiZmE5M2NiODgzYWViZGIwZGExMTY4MzgyZWZhOTBkYTU2ZTJjZmZiOTE4ZTI4ZGVkNyIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        // Man With Christmas Cap
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGMxNWMyMWQ5YzQ2MjI4MTBmODU0YzEzYTQ1YTJlMWQwYWFjZDQ5YTgyNWJlOTY4NjE2ZTZkZjAzMmVmMDc2YiIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19"
    );

    static final double WANDER_RANGE = 6.0;
    static final double WANDER_SPEED = 0.12;

    static final List<String> DIALOGUE = List.of(
        "Merry Christmas! Have you seen the lights in the square yet?",
        "I made enough cocoa for the whole street. I may have miscounted the mugs.",
        "The first snow always makes me stop and look out the window.",
        "If you hear bells, that's my scarf. I sewed a few onto the ends.",
        "The baker put a little ginger in the shortbread this year.",
        "I wrapped the presents last night. Now I have to remember which is which.",
        "My favorite ornament is the paper star my niece made.",
        "I always take the long way home when the Christmas lights are on.",
        "There's a spare pair of mittens by the door if yours get wet.",
        "I can hear the carolers from my kitchen. They sound lovely tonight.",
        "I left a little room on the tree for one more ornament.",
        "The snow makes even the busiest street sound quiet.",
        "We hung the wreath a little crooked. From across the street it looks just right.",
        "I think the best part of baking cookies is giving the first batch away.",
        "Our snowman has my old scarf. I hope the wind lets him keep it.",
        "The lanterns look especially pretty when the snow is falling.",
        "Someone brought peppermint sticks to share. I tucked one away for later.",
        "I'm practicing my harmony. So far the kettle is better at holding a note.",
        "I found a sprig of holly for the table. It looks lovely next to the candles.",
        "I hope you find a warm spot to sit and something good to eat tonight."
    );

    private GrinchVillagers() { }
}
