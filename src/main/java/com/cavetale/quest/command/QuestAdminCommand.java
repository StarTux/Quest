package com.cavetale.quest.command;

import com.cavetale.core.command.AbstractCommand;
import com.cavetale.core.command.CommandArgCompleter;
import com.cavetale.core.command.CommandWarn;
import com.cavetale.core.playercache.PlayerCache;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.config.SpeechBubbleConfig;
import com.cavetale.quest.database.SQLFinishedQuest;
import com.cavetale.quest.database.SQLPlayerQuest;
import com.cavetale.quest.quest.Quest;
import com.cavetale.quest.script.SpeechBubble;
import com.cavetale.quest.script.speaker.FixedSpeaker;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.session.QuestOutcome;
import com.cavetale.quest.session.Session;
import com.cavetale.quest.session.SessionData;
import com.cavetale.quest.util.Text;
import com.cavetale.quest.viewer.GlobalViewer;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Level;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import static net.kyori.adventure.text.Component.join;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.JoinConfiguration.separator;
import static net.kyori.adventure.text.format.NamedTextColor.*;

public final class QuestAdminCommand extends AbstractCommand<QuestPlugin> {
    public QuestAdminCommand(final QuestPlugin plugin) {
        super(plugin, "questadmin");
    }

    @Override
    public void onEnable() {
        rootNode.addChild("info").arguments("<player>")
            .description("Show active quests and quest history")
            .completers(CommandArgCompleter.PLAYER_CACHE)
            .senderCaller(this::info);
        rootNode.addChild("test").denyTabCompletion()
            .description("Test Speech Bubble")
            .senderCaller(this::test);
        rootNode.addChild("start").arguments("<player> <quest>")
            .description("Start player quest")
            .completers(
                CommandArgCompleter.NULL,
                CommandArgCompleter.supplyList(() -> List.copyOf(plugin.getQuests().getAllQuestIds()))
            )
            .senderCaller(this::start);
        rootNode.addChild("cancel").arguments("<player> <quest>")
            .description("Cancel player quest")
            .completers(
                CommandArgCompleter.NULL,
                CommandArgCompleter.produceList(this::completeActiveQuests)
            )
            .senderCaller(this::cancel);
        rootNode.addChild("reload").description("Reload quest objectives and player sessions")
            .senderCaller(this::reload);
        rootNode.addChild("reloadnpcs").denyTabCompletion()
            .description("Reload npcs.yml")
            .senderCaller(this::reloadNpcs);
        rootNode.addChild("progress").arguments("<player> <quest> [amount]")
            .description("Progress the current objective")
            .completers(
                CommandArgCompleter.NULL,
                CommandArgCompleter.produceList(this::completeActiveQuests),
                CommandArgCompleter.integer(i -> i > 0)
            )
            .senderCaller(this::progress);
    }

    private List<String> completeActiveQuests(final String[] args) {
        // Core includes the subcommand token before the player name.
        if (args.length < 2) return List.of();
        final Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) return List.of();
        final Session session = Session.of(player);
        if (session == null || !session.isEnabled()) return List.of();
        return session.getActiveQuests().stream()
            .map(run -> run.getQuest().getQuestId())
            .sorted()
            .toList();
    }

    private boolean info(final CommandSender sender, final String[] args) {
        if (args.length != 1) return false;
        final PlayerCache target = CommandArgCompleter.requirePlayerCache(args[0]);
        SessionData.load(plugin, target.getUniqueId()).whenCompleteAsync((data, error) -> {
            if (error != null) {
                plugin.getLogger().log(Level.SEVERE, "Could not load quest info for " + target.name, error);
                sender.sendMessage(text("Could not load quest info for " + target.name, RED));
                return;
            }
            sender.sendMessage(text("Quests for " + target.name, GOLD));
            final String active = data.playerQuests().stream()
                .map(SQLPlayerQuest::getQuestId)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
            sender.sendMessage(text("Active: " + (active.isEmpty() ? "none" : active)));
            for (final QuestOutcome outcome : QuestOutcome.values()) {
                final Map<String, Integer> counts = new TreeMap<>();
                for (final SQLFinishedQuest row : data.finishedQuests()) {
                    if (row.getOutcome() == outcome) counts.merge(row.getQuestId(), 1, Integer::sum);
                }
                final String quests = counts.entrySet().stream()
                    .map(entry -> entry.getValue() == 1 ? entry.getKey() : entry.getKey() + " ×" + entry.getValue())
                    .collect(Collectors.joining(", "));
                sender.sendMessage(text(outcome.name() + ": " + (quests.isEmpty() ? "none" : quests)));
            }
        }, Bukkit.getScheduler().getMainThreadExecutor(plugin));
        return true;
    }

    public boolean test(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return true;
        if (args.length == 0) return false;
        final SpeechBubbleConfig config = new SpeechBubbleConfig();
        config.setMiniMessage(String.join(" ", args));
        config.setUserChoices(
            new SpeechBubbleConfig.UserChoice("a", text("Yes")),
            new SpeechBubbleConfig.UserChoice("b", text("No")),
            new SpeechBubbleConfig.UserChoice("b", text("Ninja")),
            new SpeechBubbleConfig.UserChoice("b", text("Banana")),
            new SpeechBubbleConfig.UserChoice("b", text("Ocelot")),
            new SpeechBubbleConfig.UserChoice("b", text("La Le Li Lo Lu")),
            new SpeechBubbleConfig.UserChoice("b", text("Whodunnit")),
            new SpeechBubbleConfig.UserChoice("c", text("Maybe"))
        );
        final List<Component> split = Text.splitLetters(config.getMessage());
        sender.sendMessage(join(separator(text(".", DARK_GRAY)), split));
        final SpeechBubble bubble = new SpeechBubble(
            config,
            new FixedSpeaker(player.getEyeLocation(), player.displayName()),
            GlobalViewer.INSTANCE
        );
        plugin.getScripts().enableSpeechBubble(bubble);
        return true;
    }

    public boolean start(CommandSender sender, String[] args) {
        if (args.length != 2) return false;
        final Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            throw new CommandWarn("Player not found: " + args[0]);
        }
        final Quest quest = plugin.getQuests().getQuest(target.getUniqueId(), args[1]);
        if (quest == null) {
            throw new CommandWarn("Quest not found: " + args[1]);
        }
        if (!Session.isEnabled(target)) {
            throw new CommandWarn("Session not ready: " + target.getName());
        }
        if (!Session.of(target).startQuest(quest)) throw new CommandWarn("Quest already started");
        sender.sendMessage(text("Starting quest " + quest.getQuestId() + " for player " + target.getName() + "...", YELLOW));
        return true;
    }

    public boolean cancel(CommandSender sender, String[] args) {
        if (args.length != 2) return false;
        final Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            throw new CommandWarn("Player not found: " + args[0]);
        }
        final PlayerQuest run = requireRun(target, args[1]);
        run.cancelQuest();
        sender.sendMessage(text("Cancelled quest " + args[1] + " for " + target.getName(), YELLOW));
        return true;
    }

    private boolean reload(final CommandSender sender, final String[] args) {
        if (args.length != 0) return false;
        plugin.reloadQuests();
        sender.sendMessage(text("Reloaded quests", YELLOW));
        return true;
    }

    private boolean reloadNpcs(final CommandSender sender, final String[] args) {
        if (args.length != 0) return false;
        if (!plugin.getNpcs().reload()) throw new CommandWarn("npcs.yml has errors, see console");
        sender.sendMessage(text("Reloaded " + plugin.getNpcs().count() + " NPCs", YELLOW));
        return true;
    }

    private PlayerQuest requireRun(final Player player, final String id) {
        if (!Session.isEnabled(player)) throw new CommandWarn("Session not ready");
        final PlayerQuest run = Session.of(player).getPlayerQuest(id);
        if (run == null || !run.isActive()) throw new CommandWarn("No active quest: " + id);
        return run;
    }

    public boolean progress(final CommandSender sender, final String[] args) {
        if (args.length < 2 || args.length > 3) return false;
        final Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) throw new CommandWarn("Player not found: " + args[0]);
        final PlayerQuest run = requireRun(target, args[1]);
        final int amount = args.length == 3
            ? CommandArgCompleter.requireInt(args[2], i -> i > 0)
            : 1;
        if (amount <= 0) throw new CommandWarn("Expected a positive amount");
        run.getCurrentObjective().addProgress(run, amount);
        return true;
    }
}
