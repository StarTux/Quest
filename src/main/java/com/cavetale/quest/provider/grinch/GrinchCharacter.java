package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Cuboid;
import com.cavetale.mytems.Mytems;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.data.EntityData;
import com.cavetale.quest.entity.data.EntityDataEquipment;
import com.cavetale.quest.entity.data.EntityDataHorse;
import com.cavetale.quest.entity.data.EntityDataScale;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Wolf;
import static net.kyori.adventure.text.Component.text;

/** Each character has one spawn point. Supply the missing placements as the map is built. */
@Getter
enum GrinchCharacter implements GrinchTarget {
    GRINCH(
        text("Grinch", NamedTextColor.GREEN),
        EntityType.MANNEQUIN,
        152.5, 161, 396.5, 116f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzJhYzdjMjhiZDBkMDQyMjM4MzlhN2Q3YzM4MzQ0Y2Y1YTU0NGZhMTY0M2M1YTUxZjllODQ2MDQ2NThjNjcifX19",
        "I put up a sign that said KEEP OUT. Someone hung a wreath on it.",
        new EntityDataScale(1.25)
    ),

    MAX(
        text("Max", NamedTextColor.GOLD),
        EntityType.WOLF,
        151.5, 161.5, 398.5, 143f,
        null,
        "Wroof! Wroof!",
        entity -> {
            if (!(entity instanceof Wolf wolf)) return false;
            wolf.setSitting(true);
            wolf.setSilent(true);
            wolf.setVariant(Wolf.Variant.WOODS);
            return true;
        }
    ),

    CINDY(
        text("Cindy Lou Who", NamedTextColor.LIGHT_PURPLE),
        EntityType.MANNEQUIN,
        332.5, 64, 338.5, 180f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGU1MGVjMTdhYjg0MTZmODEyMjEyMDk1ZjY4M2JiMzkwZDY5MmIyNTE2OGQ1OTIwYWVkM2Y5MWFkYjgwNGM3YiJ9fX0=",
        "Do you think the Grinch can see our Christmas lights from his window?",
        new EntityDataScale(0.85)
    ),

    KID_1(
        text("Sledding Who-kid", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        199.5, 139, 445.5, -75f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjVjNTU1NWYwMzRiOWJkMzA5ZDcyOTAzYmU4ODU4YzgwMDM2NmFhZmJjZTg1ODU1MmRlNTQzNWI4ZTk2NjdjNCJ9fX0=",
        "Last one down the mountain has to drag the sled back up!",
        new EntityDataScale(0.8)
    ),

    KID_2(
        text("Sledding Who-kid", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        196.5, 141, 436.5, -120f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjA2ZTJhMjcwMmZiMzM1OWY4YTZiYjA3YmE3Yzk5MzFiOTU2Y2ZjODc1MWUyYzc1ODFhZjhkMmE1MmNiZTY3OSJ9fX0=",
        "Did you see how far I went that time? Mark it with your boot!",
        new EntityDataScale(0.8)
    ),

    KID_3(
        text("Sledding Who-kid", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        197.5, 140, 440.5, -88f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzI5NDAxMTdjN2EzNWNhZWMyNGVlZjAwZGE3NjFiNWMxMTQ4MWQxNzZkZjU3MTgwMjAzZmI0NGI0ZDMyMWFiMSJ9fX0=",
        "If you find a red mitten at the bottom, it's mine. I waved on the way down.",
        new EntityDataScale(0.8)
    ),

    COCOA_DRINKER_1(
        text("Who Cocoa Drinker", NamedTextColor.GOLD),
        EntityType.MANNEQUIN,
        211.5, 99, 267.5, -118f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2MxZDZkMjU5NmZmZjEyMDYxOTAwNzVjMTJmMTQ1NDhlMTVmMjVkNjU1YmYwMjRkZTE3N2RiZmM1NDhiNzkzOCJ9fX0=",
        "Hold your mug with both hands. That way the cocoa warms your mittens too.",
        new EntityDataEquipment().hand(Mytems.CHOCOLATE_MILK.createItemStack())
    ),

    COCOA_DRINKER_2(
        text("Who Cocoa Drinker", NamedTextColor.GOLD),
        EntityType.MANNEQUIN,
        208.52, 99.00, 264.07, -85.81f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzUwZDliYWVhN2VlYjJmYTY2OGQ1NmJmNWQ4ODY0MTQ1ODg5YjgxODJiOGI5OGIyZjA2NGUxNDk1ZDg1YmFhNiJ9fX0=",
        "There was a marshmallow in here a second ago. I think it's hiding under my nose.",
        new EntityDataEquipment().offHand(Mytems.CHOCOLATE_MILK.createItemStack())
    ),

    COCOA_DRINKER_3(
        text("Who Cocoa Drinker", NamedTextColor.GOLD),
        EntityType.MANNEQUIN,
        211.46, 99.00, 260.98, -7.77f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2I0M2I0ODc0ZDg2M2FmYzcwNjY5NjJmOGNkNjY4MjQxYTVkN2MwMTJmMzRmMjAwYjFjNWUzODMyMzlmZmRjNSJ9fX0=",
        "My gran stirs hers with a candy cane. You get a little more peppermint with every sip.",
        new EntityDataEquipment().hand(Mytems.CHOCOLATE_MILK.createItemStack())
    ),

    SKATER_1(
        text("Who Skater", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        371.55, 66.00, 314.58, 0.25f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjE2NTU0MWY1MzczMDI2YjgyYjBlYTUwNDU3OTVhM2FhYWE4ZDI2MDMxMGQyYmZlMzA1ZWQ3YjRhNWNiNzg0NiJ9fX0=",
        "See that wobbly figure eight? That one's mine.",
        new EntityDataEquipment().feet(Mytems.STOMPERS.createItemStack())
    ),

    SKATER_2(
        text("Who Skater", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        365.11, 66.00, 316.90, -26.44f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGIyMDk3NTJlMTQ3YWY0MThhYTFhYjg1YTA2MWE5YjgzNDg3YzAwNGNhOTVlYjY0MWI0YTFlODkwM2Q5ODc0ZSJ9fX0=",
        "I can skate backwards now! Would you tell me when I'm getting close to the bank?",
        new EntityDataEquipment().feet(Mytems.STOMPERS.createItemStack())
    ),

    SKATER_3(
        text("Who Skater", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        380.55, 66.00, 302.03, 13.98f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTRmOGRmN2IxOWFmMWFiMTYxYzZiNWE4ZjY5ZGFjZjdhMzdiOThmNGUwZmQ4NTYzNzc4YmY0NDgwZWNmNjJiZCJ9fX0=",
        "Hear that little hiss when I turn? That's my favorite sound all winter.",
        new EntityDataEquipment().feet(Mytems.STOMPERS.createItemStack())
    ),

    GIFT_SHOPKEEPER(
        text("Gift Shopkeeper", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        228.48, 122.00, 271.48, 46.38f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzFjZDg2NTY0ZTMwOGJiOGZjOWJjNzY1MzA4ZTJmZTUxYjYxZTAyYmM0MDM4MDQ0ODYyMDk2ZGIxNDk1OTg5NSJ9fX0=",
        "If it rattles, tuck a little tissue paper in the box. Keep them guessing!"
    ),

    STATIONERY_SHOPKEEPER(
        text("Stationery Shopkeeper", NamedTextColor.GREEN),
        EntityType.MANNEQUIN,
        228.51, 126.00, 244.52, 92.14f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzNlZTE1YTc2ZWJjZDhiOTc1NmY2ZjE1NWVhMWNjMzVkMDlkNjhkMGYzMmMyYzUwMjkwMDY2ZTY3NDhjOGI4YiJ9fX0=",
        "Try the silver ink on blue paper. It looks like frost on a window."
    ),

    OLD_LADY_1(
        text("Old Who", NamedTextColor.LIGHT_PURPLE),
        EntityType.MANNEQUIN,
        233.39, 65.00, 195.47, 171.92f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzAyMTJjMDIzYTNlNmViMjAyOTRlOGFhMjhjOGRlOWM0Yjg2ODNhYzRkYTc1ZjEzY2I0Mzg3NTdjYTEzMTkxNyJ9fX0=",
        "Come sit by the fire, dear. Hold this skein while I wind it?"
    ),

    OLD_LADY_2(
        text("Old Who", NamedTextColor.LIGHT_PURPLE),
        EntityType.MANNEQUIN,
        278.50, 64.00, 331.50, -22.55f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGZlZDNiYWVhNGFhMjlmOTcyMzAwZjEzMmU2MmI2M2I5Y2NhZjFlMGM4OTAyNjcxYjA5ZWQyNTY5NWNlZGY0OSJ9fX0=",
        "One red stitch, one green stitch... oh, bother, I've knit my sleeve into it again."
    ),

    OLD_LADY_3(
        text("Old Lady 3", NamedTextColor.LIGHT_PURPLE),
        EntityType.MANNEQUIN,
        240.59, 104.00, 224.57, 158.70f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjMxMTdkNWZmYzQ2ZDY5OTdkYTgyYWQyOWE1YTU2ZDljZWJiNGYyMTA1NGVkOTc3NDE0NzUwM2E4Njk5NjUyMiJ9fX0=",
        "Every snowflake on this scarf is different. You can check if you've got all afternoon."
    ),

    FISHERMAN(
        text("Who Fisherman", NamedTextColor.AQUA),
        EntityType.MANNEQUIN,
        358.54, 64.00, 265.17, 90.54f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjFiZWVjNjMwNjJmNzI1MDU1ZWEyZmZmYThlZjUwYjE1Y2Q1ZDYwMzg5ZWJmYzBiNTU2NzkzYjMyMDk3OTAwZiJ9fX0=",
        "There's room on the pier. Mind the loose board by my bucket."
    ),

    MOUNTAIN_GOAT_1(
        text("Mountain Goat", NamedTextColor.YELLOW),
        EntityType.GOAT,
        164.93, 177.50, 416.48, -62.28f,
        null,
        "Maa-aa!"
    ),

    MOUNTAIN_GOAT_2(
        text("Mountain Goat", NamedTextColor.YELLOW),
        EntityType.GOAT,
        102.83, 227.50, 394.98, -93.80f,
        null,
        "*gives your coat button an experimental nibble*"
    ),

    MOUNTAIN_GOAT_3(
        text("Mountain Goat", NamedTextColor.YELLOW),
        EntityType.GOAT,
        81.87, 254.50, 428.28, -130.91f,
        null,
        "*clacks its hooves on the rock and waits for the echo*"
    ),

    NEIGHBOUR(
        text("Who Neighbour", NamedTextColor.GREEN),
        EntityType.MANNEQUIN,
        189.57, 64.00, 288.44, -86.43f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjQxYjhmMzA5Nzc0MGFiNmIzMTU4MjUzNDc5Njk2MDAzMTA1NzNlZWUzODEwOWZlZmUzMDUwNDUxMDc4Zjk4OSJ9fX0=",
        "We take turns shovelling the path. Whichever of us wakes up first gets the easy half."
    ),

    NEIGHBOUR_2(
        text("Who Neighbour", NamedTextColor.GREEN),
        EntityType.MANNEQUIN,
        346.46, 63.00, 250.53, 0f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTRmOGRmN2IxOWFmMWFiMTYxYzZiNWE4ZjY5ZGFjZjdhMzdiOThmNGUwZmQ4NTYzNzc4YmY0NDgwZWNmNjJiZCJ9fX0=",
        "We always celebrate Christmas together. This one over there is from my neighbour."
    ),

    MAYOR(
        text("Mayor", NamedTextColor.GOLD),
        EntityType.MANNEQUIN,
        251.50, 139.00, 253.50, 0f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmM1MWE0N2NlZTEwOTJiYmUwN2M5NDViMmU0NzkyODRkMGI1OTI0NDUwOGNjYjI5YjRiOTc5ZTIzZGQ2NmMxMyJ9fX0=",
        "Does my hair look all right? They're taking the town portrait today."
    ),

    CAROLER_1(
        text("Who Caroler", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        345.47, 64.00, 281.44, 0f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzFjOTFkOTk0N2U2YWMwMmQ4YWU4Y2JlNjQzMTExZjM3ZDQzYjlhYmM2YmMyMDM4ODQyODRjZjUwYmY1ZDg5MiJ9fX0=",
        "Give us a note to start on. Last time we began so high only Max could hear the last verse.",
        new EntityDataScale(0.75)
    ),

    CAROLER_2(
        text("Who Caroler", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        348.42, 66.00, 280.45, 0f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzFjOTFkOTk0N2U2YWMwMmQ4YWU4Y2JlNjQzMTExZjM3ZDQzYjlhYmM2YmMyMDM4ODQyODRjZjUwYmY1ZDg5MiJ9fX0=",
        "You're just in time for the chorus. When I lift my mitten, sing with us!",
        new EntityDataScale(0.75)
    ),

    CAROLER_3(
        text("Who Caroler", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        341.49, 64.00, 284.44, 132.74f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzFjOTFkOTk0N2U2YWMwMmQ4YWU4Y2JlNjQzMTExZjM3ZDQzYjlhYmM2YmMyMDM4ODQyODRjZjUwYmY1ZDg5MiJ9fX0=",
        "I've got the bass part. Put your hand on the railing and feel it hum.",
        new EntityDataScale(0.75)
    ),

    CAROLER_4(
        text("Who Caroler", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        338.50, 67.00, 294.50, -178.45f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzFjOTFkOTk0N2U2YWMwMmQ4YWU4Y2JlNjQzMTExZjM3ZDQzYjlhYmM2YmMyMDM4ODQyODRjZjUwYmY1ZDg5MiJ9fX0=",
        "Would you turn the page for me? My mittens keep taking three verses at once.",
        new EntityDataScale(0.75)
    ),

    CAROLER_5(
        text("Who Caroler", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        341.50, 66.00, 293.50, -179.72f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzFjOTFkOTk0N2U2YWMwMmQ4YWU4Y2JlNjQzMTExZjM3ZDQzYjlhYmM2YmMyMDM4ODQyODRjZjUwYmY1ZDg5MiJ9fX0=",
        "We let the little Whos write the last verse. Now we have to rhyme something with pudding.",
        new EntityDataScale(0.75)
    ),

    POSTMASTER(
        text("Postmaster", NamedTextColor.GREEN),
        EntityType.MANNEQUIN,
        309.55, 64.00, 275.49, -90f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTJhNWU5NDJjNjFiNjI0Nzk3MmMwOGY2ZDU1MjYxNGIxOGVlZWE3OWM4MjMwNTBiNWQ4YTNmMGUxMWFiMDNlMyJ9fX0",
        "Another letter addressed to 'the house with the wreath'. That narrows it down to all of Whoville."
    ),

    REINDEER_1(
        text("Reindeer", NamedTextColor.GOLD),
        EntityType.HORSE,
        450.61, 76.00, 363.01, 141.31f,
        null,
        "*snorts and paws at the snow*",
        new EntityDataHorse().color(Horse.Color.BROWN).style(Horse.Style.NONE),
        new EntityDataScale(0.75)
    ),

    REINDEER_2(
        text("Reindeer", NamedTextColor.GOLD),
        EntityType.HORSE,
        440.66, 70.13, 153.60, 67.59f,
        null,
        "*nudges your pocket, then sniffs your fingers for a carrot*",
        new EntityDataHorse().color(Horse.Color.BROWN).style(Horse.Style.NONE),
        new EntityDataScale(0.75)
    ),

    REINDEER_3(
        text("Reindeer", NamedTextColor.GOLD),
        EntityType.HORSE,
        297.53, 69.37, 458.57, 158.60f,
        null,
        "*swivels one ear toward the sleigh bells in the distance*",
        new EntityDataHorse().color(Horse.Color.BROWN).style(Horse.Style.NONE),
        new EntityDataScale(0.75)
    ),

    COCOA_VENDOR(
        text("Cocoa Vendor", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        214.49, 99.19, 264.48, 90.97f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTJkYzE2Nzc3ZjRiZDFjYzViMTUzMWNhYWI5NzUxMTA4MmU1ZDk5NDg0NjA0NWU3M2MyZWY4YWZjZDk3MmYifX19",
        "Cocoa fresh off the stove! A pinch of cinnamon will keep you warm all the way home."
    ),

    KISSING_WHO_1(
        text("Who in Love", NamedTextColor.LIGHT_PURPLE),
        EntityType.MANNEQUIN,
        252.47, 93.00, 292.48, 179.70f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTcyYTUxNzY0NDFmNzI2NzFiN2U4OWU1YzU1ODNlYjVjZmJkMWI3NTViOGI1YzE2Yjk1NWZjMGVjNDA3NjU3MSIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        "We meet under this mistletoe every Christmas. This year I got here first!"
    ),

    KISSING_WHO_2(
        text("Who in Love", NamedTextColor.LIGHT_PURPLE),
        EntityType.MANNEQUIN,
        252.49, 93.00, 291.49, -0.79f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzQyMGIzM2M5NWU3YWE5YzQ1MzZjNjExZjE0Y2Q0M2U1ZGVkNDU5ZmM3NDNhN2RiZjM0Yjg5ZWYyOGM5NDFlNiIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        "I'd have got here first, but I stopped to make sure we had enough cocoa for two."
    ),

    PRODUCE_VENDOR(
        text("Produce Shopkeeper", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        241.43, 120.00, 282.30, 8.11f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTIwNWMxYTg1OTI5ODMyYjExOGI2MmEzNTJlZmEwOWRiNGZjMDM1YWE0NGFhYzY2MDA1OWMwZmRlNTc5ZmRlIn19fQ",
        "Apples for the pie, carrots for the reindeer. Mind you keep the two baskets straight!"
    ),

    FLOWER_VENDOR(
        text("Flower Shopkeeper", NamedTextColor.GREEN),
        EntityType.MANNEQUIN,
        234.73, 121.06, 277.45, 61.75f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTFlMmFmYTlkNmM1YTEwYTYxYWZkMzA4YTc3ZTI5N2ZhNDFlYTY0NDJmOTBjNjdlYTAxZmQzNGMxMGExYTBkOSIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        "A little bunch of winter roses will brighten the table clear through Christmas dinner."
    ),

    PASTRY_VENDOR(
        text("Pastry Chef", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        225.81, 124.06, 260.47, 92.48f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzhlMzdhMDU5OTYxZmIxNWE0ZTAyYjk3OGZiYmUxOTI5NWRjZDliNDVhM2MwNWJmY2Q2ZjEyMzhiZDIzIn19fQ",
        "The gingerbread is still warm. I always bake the crooked stars first, so there's something to nibble."
    ),

    WREATH_VENDOR(
        text("Wreath Shopkeeper", NamedTextColor.RED),
        EntityType.MANNEQUIN,
        225.87, 125.00, 252.01, 89.18f,
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjdjMzY4NWRhMmQ2NDZhZGU0Y2Y1YzcxZDk2ODdmMjI3M2U5Njg2ODQ4ZDZmZDUzMDc0YWY5YTM3M2MyZDRlNSIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
        "Fresh pine and red ribbon. Give this wreath a sniff and tell me it smells like anything but Christmas."
    ),

    ;

    private final Component displayName;
    private final EntityType entityType;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final String texture;
    private final String defaultDialogue;
    private final List<EntityData> entityData;
    private GrinchSled.Course course;
    @Setter private EntityInstance npc;

    /** Unplaced character, pending map coordinates. */
    GrinchCharacter(final Component name, final EntityType type, final String dialogue) {
        this(name, type, Double.NaN, Double.NaN, Double.NaN, 0f, null, dialogue);
    }

    GrinchCharacter(final Component name, final EntityType type,
                    final double x, final double y, final double z, final float yaw,
                    final String texture, final String dialogue,
                    final EntityData... entityData) {
        this.displayName = name;
        this.entityType = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.texture = texture;
        this.defaultDialogue = dialogue;
        this.entityData = List.of(entityData);
    }

    private void setCourse(final GrinchSled.Course course) {
        if (!course.bounds().contains(spawnLocation(null))) {
            throw new IllegalArgumentException("Sled start outside course: " + name());
        }
        this.course = course;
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

    static {
        final Cuboid bounds = new Cuboid(182, 96, 391, 258, 156, 481);
        KID_1.setCourse(new GrinchSled.Course(bounds, EntityType.POPLAR_BOAT));
        KID_2.setCourse(new GrinchSled.Course(bounds, EntityType.CHERRY_BOAT));
        KID_3.setCourse(new GrinchSled.Course(bounds, EntityType.ACACIA_BOAT));
    }
}
