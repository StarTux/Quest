package com.cavetale.quest.command;

import com.cavetale.core.command.AbstractCommand;
import com.cavetale.core.command.CommandWarn;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.session.Session;
import java.util.List;
import org.bukkit.entity.Player;
import static net.kyori.adventure.text.Component.text;

public final class QuestCommand extends AbstractCommand<QuestPlugin> {
    public QuestCommand(final QuestPlugin plugin) {
        super(plugin, "quest");
    }

    @Override
    public void onEnable() {
        rootNode.addChild("info").denyTabCompletion()
            .description("Info Command")
            .playerCaller(this::info);
    }

    public void info(final Player player) {
        if (!Session.isEnabled(player)) throw new CommandWarn("Session not ready");
        final List<PlayerQuest> quests = Session.of(player).getActiveQuests();
        if (quests.isEmpty()) player.sendMessage(text("No active quests"));
        for (final PlayerQuest run : quests) {
            player.sendMessage(text(run.getQuest().getQuestId() + ": ").append(run.getCurrentObjective().getDescription(run)));
        }
    }
}
