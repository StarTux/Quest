package com.cavetale.quest.session;

import com.cavetale.core.util.Json;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.database.SQLFinishedQuest;
import com.cavetale.quest.database.SQLPlayerQuest;
import com.cavetale.quest.event.QuestCompleteEvent;
import com.cavetale.quest.objective.Objective;
import com.cavetale.quest.progress.ObjectiveProgress;
import com.cavetale.quest.progress.QuestProgress;
import com.cavetale.quest.quest.Quest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Level;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public final class PlayerQuest {
    private final QuestPlugin plugin;
    @Getter private final Session session;
    @Getter private final Quest quest;
    private final SQLPlayerQuest row;
    private final Map<Class<?>, Object> customData = new HashMap<>();
    @Getter private QuestProgress progress;
    @Getter private boolean active;
    private boolean disabled;
    private boolean dirty;
    @Getter private long objectiveVisit;

    void start() {
        plugin.getDatabase().getDatabase().scheduleAsyncTask(() -> {
            try {
                if (plugin.getDatabase().getDatabase().insert(row) != 1 || row.getId() == null) {
                    throw new IllegalStateException("Missing quest row");
                }
            } catch (RuntimeException exception) {
                plugin.getLogger().log(Level.SEVERE, "Could not start " + quest.getQuestId(), exception);
                Bukkit.getScheduler().runTask(plugin, () -> session.remove(this));
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!disabled) enable();
            });
        });
    }

    void enable() {
        if (disabled) return;
        progress = Json.deserialize(row.getTag(), QuestProgress.class, QuestProgress::new);
        final int index = progress.getCurrentObjectiveIndex();
        if (index < 0 || index >= quest.getObjectives().size()) {
            plugin.getLogger().warning("Invalid saved objective " + index + " for " + quest.getQuestId() + " (row " + row.getId() + ")");
            session.remove(this);
            return;
        }
        progress.onChange(this::saveProgress);
        active = true;
        getCurrentObjective().activateForPlayer(this);
    }

    void disable() {
        disabled = true;
        if (!active) return;
        active = false;
        getCurrentObjective().deactivateForPlayer(this);
        flush();
    }

    public Player getPlayer() {
        return session.getPlayer();
    }

    public Objective getCurrentObjective() {
        return quest.getObjectives().get(progress.getCurrentObjectiveIndex());
    }

    public ObjectiveProgress getCurrentObjectiveProgress() {
        return progress.getCurrentObjectiveProgress();
    }

    private void saveProgress() {
        dirty = true;
    }

    public <T> T getCustomData(final Class<T> type, final Supplier<T> factory) {
        return type.cast(customData.computeIfAbsent(type, unused -> factory.get()));
    }

    public void removeCustomData(final Class<?> type) {
        customData.remove(type);
    }

    void tick(final boolean flush) {
        if (!active) return;
        getCurrentObjective().tick(this);
        if (active && flush) flush();
    }

    private void flush() {
        if (!dirty) return;
        dirty = false;
        final SQLPlayerQuest snapshot = new SQLPlayerQuest(session.getUuid(), quest.getQuestId());
        snapshot.setId(row.getId());
        snapshot.setTag(Json.serialize(progress));
        plugin.getDatabase().getDatabase().updateAsync(snapshot, null, "tag", "updated");
    }

    public void completeObjective(final long expectedVisit) {
        if (objectiveVisit == expectedVisit) completeObjective();
    }

    public void completeObjective() {
        if (!active) return;
        if (progress.getCurrentObjectiveIndex() + 1 < quest.getObjectives().size()) {
            enterObjective(progress.getCurrentObjectiveIndex() + 1);
        } else {
            finish(QuestOutcome.COMPLETED);
        }
    }

    private void enterObjective(final int index) {
        active = false;
        getCurrentObjective().deactivateForPlayer(this);
        if (disabled) return;
        progress.setCurrentObjectiveIndex(index);
        objectiveVisit++;
        dirty = true;
        active = true;
        getCurrentObjective().activateForPlayer(this);
    }

    public void cancelQuest() {
        finish(QuestOutcome.CANCELLED);
    }

    public void expireQuest() {
        finish(QuestOutcome.EXPIRED);
    }

    public void completeQuest() {
        finish(QuestOutcome.COMPLETED);
    }

    private void finish(final QuestOutcome outcome) {
        if (!active) return;
        final SQLFinishedQuest history = new SQLFinishedQuest();
        history.setOldId(row.getId());
        history.setPlayer(session.getUuid());
        history.setQuestId(quest.getQuestId());
        history.setOutcome(outcome);
        history.setTag(Json.serialize(progress));
        history.setStarted(row.getStarted());
        history.setEnded(new Date());
        plugin.getDatabase().archive(row, history);
        active = false;
        disabled = true;
        dirty = false;
        final boolean firstCompletion = outcome == QuestOutcome.COMPLETED && !session.hasCompletedQuest(quest);
        session.getFinishedQuests().add(new FinishedQuest(history));
        session.remove(this);
        try {
            getCurrentObjective().deactivateForPlayer(this);
        } finally {
            if (outcome == QuestOutcome.COMPLETED) {
                final Player player = getPlayer();
                if (player != null) {
                    player.playSound(player, Sound.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6f, 1.25f);
                }
                new QuestCompleteEvent(this, firstCompletion).callEvent();
            }
        }
    }
}
