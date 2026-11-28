package com.cavetale.quest.quest;

import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.objective.Objective;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import lombok.RequiredArgsConstructor;

/**
 * A quest manager.
 */
@RequiredArgsConstructor
public final class Quests {
    private final QuestPlugin plugin;
    private final Map<String, Quest> questMap = new HashMap<>();

    public void disable() {
        unload();
        questMap.clear();
    }

    public void load() {
        for (final Quest quest : questMap.values()) {
            quest.getObjectives().forEach(Objective::enable);
        }
    }

    public void unload() {
        for (final Quest quest : questMap.values()) {
            quest.getObjectives().reversed().forEach(Objective::disable);
        }
    }

    /**
     * This is where quest providers can register their own quests.
     */
    public boolean enableQuest(final Quest quest) {
        if (quest.getQuestId() == null) {
            plugin.getLogger().log(Level.SEVERE, "Quest without id", new IllegalArgumentException("quest=" + quest));
            return false;
        }
        if (questMap.containsKey(quest.getQuestId())) {
            plugin.getLogger().log(Level.SEVERE, "Duplicate quest id", new IllegalArgumentException("id=" + quest.getQuestId()));
            return false;
        }
        plugin.getLogger().info("[Quests] Registering: " + quest.getQuestId());
        questMap.put(quest.getQuestId(), quest);
        quest.getObjectives().forEach(Objective::enable);
        return true;
    }

    /** Resolve a stored id for its owner. Definitions currently come from the shared registry. */
    public Quest getQuest(final UUID playerId, final String questId) {
        return questMap.get(questId);
    }

    public Set<String> getAllQuestIds() {
        return Set.copyOf(questMap.keySet());
    }
}
