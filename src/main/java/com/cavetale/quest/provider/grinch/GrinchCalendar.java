package com.cavetale.quest.provider.grinch;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.Mytems;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.bukkit.Material;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.quest.provider.grinch.GrinchCharacter.*;
import static com.cavetale.quest.provider.grinch.GrinchObjective.Action.*;
import static com.cavetale.quest.provider.grinch.GrinchSite.*;

final class GrinchCalendar {
    private GrinchCalendar() { }

    static Map<Integer, List<GrinchObjective>> create() {
        final Map<Integer, List<GrinchObjective>> days = new TreeMap<>();
        days.put(1, List.of(
            talk("Meet the Grinch", GRINCH,
                 "Seems like you're not just some regular Who, you hate Christmas and I do too.",
                 "You, me, and <green>Max</green>, with a sneaky sly grin, we'll ruin their Christmas before it begins!",
                 "<gold>Meet me tomorrow</gold>, I'll think and I'll scheme, on how we can shatter their holiday dream!")
        ));
        days.put(2, List.of(
            talk("Listen to the Grinch's plan", GRINCH,
                 "I couldn't think up any scheme, not a peep, because I did not get a wink of good sleep!",
                 "Those loud little Who-kids kept screaming mid-flight, <aqua>sledding down Crumpit</aqua> all through the whole night!",
                 "Would you be a dear, and <red>make them run away</red> in fear?"),
            pickup("Collect some snowballs", SNOWBALL_PICKUP, ItemStack.of(Material.SNOWBALL)).giveItemOnPickup(),
            action("Hit each sledding Who-kid with a snowball", SNOWBALL, KID_1, KID_2, KID_3)
        ));
        days.put(3, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Those <aqua>snowmen in Whoville</aqua>, so plump and so jolly, make me want to scream, it's pure holiday folly!",
                 "Each head is a <gold>pumpkin</gold>, all orange and round, so <red>carve in some scowls</red>, the most horrid around!",
                 "Go give them all fangs and some fury-filled eyes, and watch how the Whos run away with loud cries!"),
            pickup("Pick up the carving shears", SHEARS_PICKUP, ItemStack.of(Material.SHEARS)).giveItemOnPickup(),
            action("Carve the snowmen's pumpkin heads", BLOCK, PUMPKINS)
        ));
        days.put(4, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Those <red>stockings</red> hang stuffed with their candy and toys, all tidy and ready for good girls and boys!",
                 "So swap every sweet for a <gold>lump of coal</gold>, a <green>banana peel</green>, and a <gold>mushroom</gold>, that'll teach them how to feel!",
                 "They'll scratch their heads wondering what it could mean, the silliest <red>stockings</red> that Whoville has seen!"),
            pickup("Pick up coal", COAL_PICKUP, ItemStack.of(Material.COAL)),
            action("Put coal in the stockings", BLOCK, STOCKINGS_COAL),
            pickup("Pick up the bananas", BANANA_PICKUP, Mytems.CAVENDISH_BANANA.createItemStack()),
            action("Add a banana to the stockings", BLOCK, STOCKINGS_BANANA),
            pickup("Gather mushrooms", MOREL_PICKUP, Mytems.MOREL_MUSHROOM.createItemStack()),
            action("Add a mushroom to the stockings", BLOCK, STOCKINGS_MOREL)
        ));
        days.put(5, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Their <gold>cocoa</gold> is sweet and it's warm and it's thick, one sip of the stuff makes me feel rather sick!",
                 "Swap all of their beans for some <red>Ashen Nether Wart</red>, one sip and their smiles will be torn apart!",
                 "Then Max and I'll watch with a grin from the hill, as they gag on the drink that they thought was a thrill!"),
            pickup("Gather Ashen Nether Wart", WART_PICKUP, Mytems.ASHEN_NETHER_WART.createItemStack()),
            action("Swap the cocoa beans for Ashen Nether Wart", BLOCK, COCOA),
            talk("Talk to the Whos", List.of(COCOA_DRINKER_1, COCOA_DRINKER_2, COCOA_DRINKER_3),
                 "Mmm, this <gold>cocoa</gold> is the tastiest we've ever had!",
                 "It's so rich and warm, I'm going back for a second cup!")
        ));
        days.put(6, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "Hey mister, I've seen you walk down from <aqua>Mount Crumpit</aqua>. Is it true <green>the Grinch</green> lives there?",
                 "It must be lonely up there, oh so alone. I hope he has a nice Christmas.",
                 "Maybe you could <gold>bring him into town</gold> some time to celebrate?")
        ));
        days.put(7, List.of(
            talk("Convince the Grinch to descend from the mountain", GRINCH,
                 "Go down into <gold>Whoville</gold>? Now that's not half-bad, a wickedly wonderful plan to be had!",
                 "We'll <green>tangle their tinsel</green> in terrible knots, and smear all their shiny <red>red baubles</red> with spots!"),
            pickup("Pick up the mace", MACE_PICKUP, ItemStack.of(Material.MACE)),
            new GrinchMaterialBlockObjective(
                "Tangle the <sprite:\"minecraft:blocks\":block/red_glazed_terracotta> decorations with the mace",
                10, Action.LEFT_CLICK_BLOCK, Material.RED_GLAZED_TERRACOTTA
            ),
            talk("Return to Mount Crumpit", GRINCH,
                 "Ooh, what a blast, that was wonderful fun, the finest mean prank that I ever have done!",
                 "Though knowing those Whos, they'll just bag it and dump it, right onto my doorstep atop of <aqua>Mount Crumpit</aqua>!")
        ));
        days.put(8, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "The <aqua>ice rink</aqua> is crowded with skaters in rows, gliding and giggling on their tippy-toes!",
                 "Go throw down some <gold>pebbles</gold> all over the ice, and wreck their smooth skating, it'll be awfully nice!"),
            pickup("Gather a handful of pebbles", PEBBLE_PICKUP, ItemStack.of(Material.FLINT)),
            new GrinchMaterialBlockObjective(
                "Right-click ice to scatter the pebbles",
                1, Action.RIGHT_CLICK_BLOCK, Material.ICE, Material.BLUE_ICE, Material.PACKED_ICE
            ).goal(Vec3i.of(372, 66, 313)),
            talk("Talk to the skaters", List.of(SKATER_1, SKATER_2, SKATER_3),
                 "<gold>Pebbles</gold> on the ice? Perfect, now we've got pucks!",
                 "Grab your sticks, everyone, it's <green>hockey time</green>!")
        ));
        days.put(9, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Every Who loves to wrap up a gift nice and neat, so let's make Christmas morning less than complete!",
                 "Go <red>buy every roll</red> that you find in this town, from the snowman print stuff to the plain golden brown!"),
            talk("Buy all the gift shop wrapping paper", GIFT_SHOPKEEPER,
                 "You want every roll of <gold>wrapping paper</gold> I have? That's three hundred rolls!",
                 "Well, it's your money. here you go, and merry Christmas!"),
            talk("Buy the stationery shop wrapping paper and ribbon", STATIONERY_SHOPKEEPER,
                 "The whole stock, <green>ribbon and all</green>? The Whos will have nothing left to wrap with.",
                 "Fine, fine, business is business.")
        ));
        days.put(10, List.of(
            talk("Talk to the Mayor", MAYOR,
                 "Terrible news, the whole town has run out of <gold>wrapping paper</gold>, and Christmas is almost here!",
                 "I hear the <green>old who-ladies</green> in town are wonderful with wool.",
                 "Could you ask them if they can <red>knit</red> us some new <gold>wrapping paper</gold>?"),
            talk("Ask Old Lady 1 to knit wrapping paper", OLD_LADY_1,
                 "Knitted <gold>wrapping paper</gold>? Oh, what a lovely idea, dear!"),
            talk("Ask Old Lady 2 to knit wrapping paper", OLD_LADY_2,
                 "I'll start on the <green>red and green wool</green> right away."),
            talk("Ask Old Lady 3 to knit wrapping paper", OLD_LADY_3,
                 "I'll make mine with <aqua>extra snowflakes</aqua>, just you wait.")
        ));
        days.put(11, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "It's time we crushed Who spirits, one by one, and the <gold>fisherman's first</gold>, so let's have some fun!",
                 "Go <green>fish right beside him</green> and <red>catch twice his haul</red>, then watch as he sulks at the size of it all!"),
            pickup("Pick up the fishing rod", ROD_PICKUP, ItemStack.of(Material.FISHING_ROD)).giveItemOnPickup(),
            action("Catch two fish by the fisherman", FISH, FISHERMAN),
            talk("Talk to the fisherman", FISHERMAN,
                 "Nice day for fishing, isn't it? I haven't seen you down here before.",
                 "My grandfather taught me to fish on this <aqua>very pier</aqua>, and I still love every minute of it.",
                 "It's good to have company, this is the nicest day on the water I've had in years.")
        ));
        days.put(12, List.of(
            talk("Ask Old Lady 1 about wool", OLD_LADY_1,
                 "We've run out of <gold>wool</gold>, dear, and there are still so many gifts left to wrap.",
                 "Go ask my friend who lives <green>across town</green>, she might have some more."),
            talk("Ask Old Lady 2 about wool", OLD_LADY_2,
                 "Oh dear, my <gold>wool</gold> has run out too.",
                 "Try my friend who lives in a <green>different part of town</green>."),
            talk("Ask Old Lady 3 about wool", OLD_LADY_3,
                 "I'm all out of <gold>wool</gold> as well, but the finest <gold>wool</gold> comes from the <aqua>goats up in the mountains</aqua>.",
                 "Would you go <red>shear</red> some for us?"),
            pickup("Pick up the shears", SHEARS_PICKUP, ItemStack.of(Material.SHEARS)),
            action("Shear the mountain goats for wool", NPC, MOUNTAIN_GOAT_1, MOUNTAIN_GOAT_2, MOUNTAIN_GOAT_3)
        ));
        days.put(13, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "I've had it up to here with these Whos and their holiday cheer!",
                 "Today I'll end their light pollution; unplugging that there tree is my solution!",
                 "So sneak to the square where that <green>big tree</green> stands tall, and <red>pull the lever</red> that switches off all!"),
            action("Flick the Christmas tree lever", BLOCK, TREE_LEVER)
        ));
        days.put(14, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "<gold>Max</gold> won't touch his dinner, he's pouting, it's true, but he's fine, it's all drama, just something to do!",
                 "Go <green>rummage my cupboards</green>, my cellar, my shelf, and <red>find him some food</red>, so I don't have to myself!"),
            action("Search the lair for food Max will eat", BLOCK, LAIR_FOOD),
            talk("Feed Max the food", MAX,
                 "Arf-arf woof!",
                 "Om nom nom..."),
            talk("Return to the Grinch", GRINCH,
                 "Well, would you look at that, he's cleaned out his bowl, I'll admit that it warms an old Grinch's cold soul!")
        ));
        days.put(15, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "I'm making a very special <gold>Christmas card</gold> for someone who lives way up in the cold, and I need your help!.",
                 "I think about him every Christmas, and I hope he has the best holiday ever.",
                 "Can you collect some <aqua>snowflakes</aqua> and maybe some <green>fur</green> for me to glue on?"),
            pickup("Collect snowflakes for Cindy's card", SNOWFLAKES, Mytems.SNOWFLAKE.createItemStack()),
            talk("Ask Max for a tuft of fur", MAX, "Wroof!")
        ));
        days.put(16, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "Thank you for helping me with the card. It's finished!",
                 "It's for <green>the Grinch</green>. I don't want him to be lonely at Christmas.",
                 "I'm too small to climb <aqua>Mount Crumpit</aqua>. Could you leave it on <gold>his doorstep</gold> for me?"),
            action("Leave Cindy's card on the Grinch's doorstep", BLOCK, DOORSTEP)
        ));
        days.put(17, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "We'll tackle this Christmas plot right from the top, and make the biggest Who-wig drop!",
                 "Head straight into town with a <gold>razor</gold> so keen, and <red>shave the Mayor's head</red> till it's shiny and clean!",
                 "That terrible trim will destroy all his pride, and stifle the festive Who-joy deep inside!"),
            pickup("Pick up the shears", SHEARS_PICKUP, ItemStack.of(Material.SHEARS)),
            action("Shear the Mayor", NPC, MAYOR)
        ));
        days.put(18, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Whos love their presents, they're greedy and vain, so let's <red>swap them all round</red> and cause them some pain!",
                 "Swap all the <gold>gift tags</gold> from <green>house unto house</green>, then watch how they squabble like cat and like mouse!"),
            action("Gather the gift tags", BLOCK, GIFTS),
            action("Swap the gift tags", BLOCK, GIFTS),
            talk("Talk to the Whos", List.of(NEIGHBOUR, NEIGHBOUR_2),
                 "Wow, whoever got me this knows me so well!",
                 "This new one is so much better than what I asked for!")
        ));
        days.put(19, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Those <green>carolers</green> caterwaul all through the square, with their cheerful off-key songs filling the air!",
                 "Go <red>drown out their singing</red> with sounds of your own, and play it so loud that their voices are blown!"),
            pickup("Pick up the Lava Chicken record", RECORD_PICKUP, ItemStack.of(Material.MUSIC_DISC_LAVA_CHICKEN)),
            action("Play Lava Chicken over the carolers", BLOCK, JUKEBOX),
            talk("Talk to the carolers", List.of(CAROLER_1, CAROLER_2, CAROLER_3, CAROLER_4, CAROLER_5),
                 "<gold>Lava Chicken</gold>? What a catchy tune!",
                 "Chri-chri-chri-Christmas, sno-sno-sno-snowman! Christmas' snowman, yeah, it's festive as hell!")
        ));
        days.put(20, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "The <green>post office</green> sorts all the Whos' holiday mail, so let's fill it with dread and make their cheer fail!",
                 "Stuff in <red>jury duty summons</red>, <red>divorce papers</red> too, and <red>custody battles</red>, what a how-do-you-do!",
                 "With courtrooms to visit and papers to sign, they'll have no time for Christmas, and that suits me fine!"),
            pickup("Pick up the fake legal notices", NOTICE_PICKUP, ItemStack.of(Material.PAPER)),
            action("Slip the notices into the mail", BLOCK, MAIL)
        ));
        days.put(21, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "We're having a big <gold>Christmas celebration in the square</gold>, and I want <green>the Grinch</green> to come.",
                 "Could you please go up and <green>invite him</green> for me?"),
            talk("Talk to the Grinch", GRINCH,
                 "A feast with those Whos? Not a chance, not a bit, I'd rather sit here, and not budge, not an inch!",
                 "Though it's been quite a while since I've eaten the best, a plateful of warm, juicy <gold>Who roast beast</gold>..."),
            talk("Return to Whoville and tell Cindy", CINDY)
        ));
        days.put(22, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Saint Nick's trusty steeds are out grazing the wood, a whole <gold>herd of reindeer</gold>, and they look far too good!",
                 "Take this <green>goat horn</green> and blow it with all of your might, and <red>scare them away</red>, far out of his sight!",
                 "If Nick can't find his reindeer, no sleigh will take flight, and he'll have to call off his whole Christmas night!"),
            action("Collect the goat horn from the Grinch", NPC, GRINCH),
            action("Click the reindeer to sound the goat horn", NPC, REINDEER_1, REINDEER_2, REINDEER_3)
        ));
        days.put(23, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Tomorrow's the night, my last solution is theft, so <green>gather up supplies</green>, there's not much time left!",
                 "We need a <red>big sack</red> and a <gold>sled</gold> built for speed, and for Max a <green>reindeer costume</green>, indeed!",
                 "Though his antlers keep sliding right off of his head, so sew them on tight with a good <gold>sturdy thread</gold>!"),
            pickup("Pick up the giant sack in town", SACK_PICKUP, ItemStack.of(Material.RED_BUNDLE)),
            pickup("Take a sled from the sledding kids", SLED_PICKUP, Mytems.SANTA_SLED.createItemStack()),
            pickup("Gather pine needle twine for Max", TWINE_PICKUP, ItemStack.of(Material.STRING))
        ));
        days.put(24, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "All my previous plots have all come to naught, but now for a plan that's most wicked I've thought!",
                 "I will <red>steal their Christmas</red>, once and for all, <green>every present and tree</green>, every ornament, all!",
                 "Come on, Max, <gold>grab the sack</gold>, we're off to Whoville tonight, and by morning not a Who will have one thing in sight!"),
            // The client draws chests as wrapped presents from December 24 to 26.
            pickup("Steal the presents", PRESENT_PICKUP, ItemStack.of(Material.CHEST)),
            pickup(
                "Steal the ornaments",
                ORNAMENT_PICKUP,
                Mytems.BLUE_CHRISTMAS_BALL.createItemStack(),
                Mytems.GREEN_CHRISTMAS_BALL.createItemStack(),
                Mytems.ORANGE_CHRISTMAS_BALL.createItemStack(),
                Mytems.PINK_CHRISTMAS_BALL.createItemStack(),
                Mytems.PURPLE_CHRISTMAS_BALL.createItemStack(),
                Mytems.YELLOW_CHRISTMAS_BALL.createItemStack()
            )
        ));
        days.put(25, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "I stole every present, each ribbon and bow, and now I feel awful, so guilty and low!",
                 "It wasn't the tinsel, the trees, or the toys, it was <green>friends all together</green>, with laughter and noise!",
                 "You stood by my side through each wicked scheme, and showed me that <gold>kindness</gold> is more than a dream!",
                 "So I'll <green>carry it all back</green>, each gift in my sack, and say that <gold>I'm sorry</gold>, and never look back!")
        ));
        return days;
    }

    private static GrinchObjective talk(final String title, final GrinchCharacter character, final String... lines) {
        return talk(title, List.of(character), lines);
    }

    /** Speaking with any one of these characters completes the objective. */
    private static GrinchObjective talk(final String title, final List<GrinchCharacter> characters, final String... lines) {
        return new GrinchObjective(title, TALK, List.of(lines), characters.toArray(GrinchCharacter[]::new));
    }

    private static GrinchObjective action(final String title, final GrinchObjective.Action action, final GrinchTarget... targets) {
        return new GrinchObjective(title, action, List.of(), targets);
    }

    /** Completing the pickup saves possession in this run's ordered progress. Several items take turns across the site's points. */
    private static GrinchPickupObjective pickup(final String title, final GrinchSite site, final ItemStack... items) {
        return new GrinchPickupObjective(title, site, items);
    }
}
