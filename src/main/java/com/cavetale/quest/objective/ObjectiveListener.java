package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.session.Session;
import java.util.function.BiConsumer;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

public final class ObjectiveListener implements Listener {
    public static <T extends Objective> void dispatch(
        final Player player,
        final Class<T> type,
        final QuestFilterInput input,
        final BiConsumer<T, PlayerQuest> callback
    ) {
        Session.applyIfEnabled(
            player,
            session -> {
                for (final PlayerQuest run : session.getActiveQuests()) {
                    if (!run.isActive()) continue;
                    final Objective objective = run.getCurrentObjective();
                    if (type.isInstance(objective) && run.getQuest().accepts(input) && objective.accepts(input)) {
                        callback.accept(type.cast(objective), run);
                    }
                }
            }
        );
    }
}
