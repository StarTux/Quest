package com.cavetale.quest.provider.grinch;

import com.cavetale.mytems.Mytems;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import static com.cavetale.quest.provider.grinch.GrinchObjective.Action.*;
import static com.cavetale.quest.provider.grinch.GrinchSite.*;

final class GrinchCalendar {
    private GrinchCalendar() { }

    static Map<Integer, List<GrinchObjective>> create() {
        final Map<Integer, List<GrinchObjective>> days = new TreeMap<>();
        days.put(1, List.of(
            talk("Meet the Grinch", GRINCH,
                 "Seems like you're not just some regular Who, you hate Christmas and I do too.",
                 "You, me, and Max, with a sneaky sly grin, we'll ruin their Christmas before it begins!",
                 "Meet me tomorrow, I'll think and I'll scheme, on how we can shatter their holiday dream!")
        ));
        days.put(2, List.of(
            talk("Listen to the Grinch's plan", GRINCH,
                 "I couldn't think up any scheme, not a peep, because I did not get a wink of good sleep!",
                 "Those loud little Who-kids kept screaming mid-flight, sledding down Crumpit all through the whole night!",
                 "Would you be a dear, and make them run away in fear?"),
            action("Hit the sledding Who-kids with snowballs", KIDS, SNOWBALL)
        ));
        days.put(3, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Those snowmen in Whoville, so plump and so jolly, make me want to scream, it's pure holiday folly!",
                 "Each head is a pumpkin, all orange and round, so carve in some scowls, the most horrid around!",
                 "Go give them all fangs and some fury-filled eyes, and watch how the Whos run away with loud cries!"),
            block("Carve the snowmen's pumpkin heads", PUMPKINS, Material.SHEARS)
        ));
        days.put(4, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Those stockings hang stuffed with their candy and toys, all tidy and ready for good girls and boys!",
                 "So swap every sweet for a lump of coal, a banana peel, and a mushroom, that'll teach them how to feel!",
                 "They'll scratch their heads wondering what it could mean, the silliest stockings that Whoville has seen!"),
            block("Put coal in the stockings", STOCKINGS, Material.COAL),
            customItem("Add a banana to the stockings", STOCKINGS, "cavendish_banana"),
            customItem("Add a morel mushroom to the stockings", STOCKINGS, "morel_mushroom")
        ));
        days.put(5, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Their cocoa is sweet and it's warm and it's thick, one sip of the stuff makes me feel rather sick!",
                 "Swap all of their beans for some Ashen Nether Wart, one sip and their smiles will be torn apart!",
                 "Then Max and I'll watch with a grin from the hill, as they gag on the drink that they thought was a thrill!"),
            customItem("Swap the cocoa beans for Ashen Nether Wart", COCOA, "ashen_nether_wart"),
            talk("Talk to the Whos", DRINKERS,
                 "Mmm, this cocoa is the tastiest we've ever had!",
                 "It's so rich and warm, I'm going back for a second cup!")
        ));
        days.put(6, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "Hey mister, I've seen you walk down from Mount Crumpit. Is it true the Grinch lives there?",
                 "It must be lonely up there, oh so alone. I hope he has a nice Christmas.",
                 "Maybe you could bring him into town some time to celebrate?")
        ));
        days.put(7, List.of(
            talk("Convince the Grinch to descend from the mountain", GRINCH,
                 "Go down into Whoville? Now that's not half-bad, a wickedly wonderful plan to be had!",
                 "We'll tangle their tinsel in terrible knots, and smear all their shiny red baubles with spots!"),
            block("Tangle the decorations with a mace", DECORATIONS, Material.MACE),
            talk("Return to Mount Crumpit", GRINCH,
                 "Ooh, what a blast, that was wonderful fun, the finest mean prank that I ever have done!",
                 "Though knowing those Whos, they'll just bag it and dump it, right onto my doorstep atop of Mount Crumpit!")
        ));
        days.put(8, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "The ice rink is crowded with skaters in rows, gliding and giggling on their tippy-toes!",
                 "Go throw down some pebbles all over the ice, and wreck their smooth skating, it'll be awfully nice!"),
            action("Throw pebbles onto the ice rink", ICE, DROP),
            talk("Talk to the skaters", SKATERS,
                 "Pebbles on the ice? Perfect, now we've got pucks!",
                 "Grab your sticks, everyone, it's hockey time!")
        ));
        days.put(9, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Every Who loves to wrap up a gift nice and neat, so let's make Christmas morning less than complete!",
                 "Go buy every roll that you find in this town, from the snowman print stuff to the plain golden brown!"),
            talk("Buy all the gift shop wrapping paper", GIFT_SHOPKEEPER,
                 "You want every roll of wrapping paper I have? That's three hundred rolls!",
                 "Well, it's your money. here you go, and merry Christmas!"),
            talk("Buy the stationery shop wrapping paper and ribbon", STATIONERY_SHOPKEEPER,
                 "The whole stock, ribbon and all? The Whos will have nothing left to wrap with.",
                 "Fine, fine, business is business.")
        ));
        days.put(10, List.of(
            talk("Talk to the Mayor", MAYOR,
                 "Terrible news, the whole town has run out of wrapping paper, and Christmas is almost here!",
                 "I hear the old who-ladies in town are wonderful with wool.",
                 "Could you ask them if they can knit us some new wrapping paper?"),
            talk("Ask Old Lady 1 to knit wrapping paper", OLD_LADY_1,
                 "Knitted wrapping paper? Oh, what a lovely idea, dear!"),
            talk("Ask Old Lady 2 to knit wrapping paper", OLD_LADY_2,
                 "I'll start on the red and green wool right away."),
            talk("Ask Old Lady 3 to knit wrapping paper", OLD_LADY_3,
                 "I'll make mine with extra snowflakes, just you wait.")
        ));
        days.put(11, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "It's time we crushed Who spirits, one by one, and the fisherman's first, so let's have some fun!",
                 "Go fish right beside him and catch twice his haul, then watch as he sulks at the size of it all!"),
            action("Catch two fish beside the Who fisherman", FISHERMAN, FISH),
            talk("Talk to the fisherman", FISHERMAN,
                 "Nice day for fishing, isn't it? I haven't seen you down here before.",
                 "My grandfather taught me to fish on this very pier, and I still love every minute of it.",
                 "It's good to have company, this is the nicest day on the water I've had in years.")
        ));
        days.put(12, List.of(
            talk("Ask Old Lady 1 about wool", OLD_LADY_1,
                 "We've run out of wool, dear, and there are still so many gifts left to wrap.",
                 "Go ask my friend who lives across town, she might have some more."),
            talk("Ask Old Lady 2 about wool", OLD_LADY_2,
                 "Oh dear, my wool has run out too.",
                 "Try my friend who lives in a different part of town."),
            talk("Ask Old Lady 3 about wool", OLD_LADY_3,
                 "I'm all out of wool as well, but the finest wool comes from the goats up in the mountains.",
                 "Would you go shear some for us?"),
            new GrinchObjective("Shear the mountain goats for wool", GOATS, NPC, item -> item.getType() == Material.SHEARS, List.of())
        ));
        days.put(13, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "I've had it up to here with these Whos and their holiday cheer!",
                 "Today I'll end their light pollution; unplugging that there tree is my solution!",
                 "So sneak to the square where that big tree stands tall, and pull the lever that switches off all!"),
            action("Flick the Christmas tree lever", TREE_LEVER, BLOCK)
        ));
        days.put(14, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Max won't touch his dinner, he's pouting, it's true, but he's fine, it's all drama, just something to do!",
                 "Go rummage my cupboards, my cellar, my shelf, and find him some food, so I don't have to myself!"),
            action("Search the lair for food Max will eat", LAIR_FOOD, BLOCK),
            action("Feed Max the food from the lair", MAX, NPC),
            talk("Return to the Grinch", GRINCH,
                 "Well, would you look at that, he's cleaned out his bowl, I'll admit that it warms an old Grinch's cold soul!")
        ));
        days.put(15, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "I'm making a very special Christmas card for someone who lives way up in the cold, and I need your help!.",
                 "I think about him every Christmas, and I hope he has the best holiday ever.",
                 "Can you collect some snowflakes and maybe some fur for me to glue on?"),
            action("Collect snowflakes for Cindy's card", SNOW_LAYERS, BLOCK),
            talk("Ask Max for a tuft of fur", MAX, "Wroof!")
        ));
        days.put(16, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "Thank you for helping me with the card. It's finished!",
                 "It's for the Grinch. I don't want him to be lonely at Christmas.",
                 "I'm too small to climb Mount Crumpit. Could you leave it on his doorstep for me?"),
            action("Leave Cindy's card on the Grinch's doorstep", DOORSTEP, BLOCK)
        ));
        days.put(17, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "We'll tackle this Christmas plot right from the top, and make the biggest Who-wig drop!",
                 "Head straight into town with a razor so keen, and shave the Mayor's head till it's shiny and clean!",
                 "That terrible trim will destroy all his pride, and stifle the festive Who-joy deep inside!"),
            new GrinchObjective("Shear the Mayor", MAYOR, NPC, item -> item.getType() == Material.SHEARS, List.of())
        ));
        // TODO Pair the neighbours' gift locations if the final map requires specific exchanges.
        days.put(18, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Whos love their presents, they're greedy and vain, so let's swap them all round and cause them some pain!",
                 "Swap all the gift tags from house unto house, then watch how they squabble like cat and like mouse!"),
            action("Swap the gift tags between neighbouring houses", GIFTS, BLOCK),
            talk("Talk to the Whos", NEIGHBOURS,
                 "Wow, whoever got me this knows me so well!",
                 "This new one is so much better than what I asked for!")
        ));
        days.put(19, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Those carolers caterwaul all through the square, with their cheerful off-key songs filling the air!",
                 "Go drown out their singing with sounds of your own, and play it so loud that their voices are blown!"),
            block("Play Lava Chicken over the carolers", JUKEBOX, Material.MUSIC_DISC_LAVA_CHICKEN),
            talk("Talk to the carolers", CAROLERS,
                 "Lava Chicken? What a catchy tune!",
                 "Chri-chri-chri-Christmas, sno-sno-sno-snowman! Christmas' snowman, yeah, it's festive as hell!")
        ));
        days.put(20, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "The post office sorts all the Whos' holiday mail, so let's fill it with dread and make their cheer fail!",
                 "Stuff in jury duty summons, divorce papers too, and custody battles, what a how-do-you-do!",
                 "With courtrooms to visit and papers to sign, they'll have no time for Christmas, and that suits me fine!"),
            customItem("Slip the notices into the mail", MAIL, "love_letter")
        ));
        days.put(21, List.of(
            talk("Talk to Cindy Lou Who", CINDY,
                 "We're having a big Christmas celebration in the square, and I want the Grinch to come.",
                 "Could you please go up and invite him for me?"),
            talk("Talk to the Grinch", GRINCH,
                 "A feast with those Whos? Not a chance, not a bit, I'd rather sit here, and not budge, not an inch!",
                 "Though it's been quite a while since I've eaten the best, a plateful of warm, juicy Who roast beast..."),
            // TODO Add Cindy's return dialogue when written. A click acknowledges delivery meanwhile.
            talk("Return to Whoville and tell Cindy", CINDY)
        ));
        // TODO Add the personal scare-away animation once the reindeer models are ready.
        days.put(22, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Saint Nick's trusty steeds are out grazing the wood, a whole herd of reindeer, and they look far too good!",
                 "Take this goat horn and blow it with all of your might, and scare them away, far out of his sight!",
                 "If Nick can't find his reindeer, no sleigh will take flight, and he'll have to call off his whole Christmas night!"),
            action("Blow the goat horn near the reindeer", REINDEER, HORN)
        ));
        // TODO Bind the sled pickup to the final boat prop once the sledding scene is built.
        days.put(23, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "Tomorrow's the night, my last solution is theft, so gather up supplies, there's not much time left!",
                 "We need a big sack and a sled built for speed, and for Max a reindeer costume, indeed!",
                 "Though his antlers keep sliding right off of his head, so sew them on tight with a good sturdy thread!"),
            action("Gather the giant sack in town", SACK, BLOCK),
            action("Take a sled from the sledding kids", SLED, BLOCK),
            action("Gather pine needle twine for Max", TWINE, BLOCK)
        ));
        // TODO Wire the finished minigames to GrinchProvider.onMinigameWon(player, gamePoint).
        days.put(24, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "All my previous plots have all come to naught, but now for a plan that's most wicked I've thought!",
                 "I will steal their Christmas, once and for all, every present and tree, every ornament, all!",
                 "Come on, Max, grab the sack, we're off to Whoville tonight, and by morning not a Who will have one thing in sight!"),
            action("Steal the decorations and presents", MINIGAMES, MINIGAME)
        ));
        days.put(25, List.of(
            talk("Talk to the Grinch", GRINCH,
                 "I stole every present, each ribbon and bow, and now I feel awful, so guilty and low!",
                 "It wasn't the tinsel, the trees, or the toys, it was friends all together, with laughter and noise!",
                 "You stood by my side through each wicked scheme, and showed me that kindness is more than a dream!",
                 "So I'll carry it all back, each gift in my sack, and say that I'm sorry, and never look back!")
        ));
        return days;
    }

    private static GrinchObjective talk(final String title, final GrinchSite site, final String... lines) {
        return new GrinchObjective(title, site, TALK, item -> true, List.of(lines));
    }

    private static GrinchObjective action(final String title, final GrinchSite site, final GrinchObjective.Action action) {
        return new GrinchObjective(title, site, action, item -> true, List.of());
    }

    private static GrinchObjective block(final String title, final GrinchSite site, final Material material) {
        return new GrinchObjective(title, site, BLOCK, item -> item != null && item.getType() == material, List.of());
    }

    private static GrinchObjective customItem(final String title, final GrinchSite site, final String id) {
        return new GrinchObjective(title, site, BLOCK, item -> {
            if (!Bukkit.getPluginManager().isPluginEnabled("Mytems")) return false;
            final Mytems mytem = Mytems.forItem(item);
            return mytem != null && id.equals(mytem.getId());
        }, List.of());
    }
}
