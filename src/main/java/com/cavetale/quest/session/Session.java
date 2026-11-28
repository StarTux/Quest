package com.cavetale.quest.session;

import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.database.SQLFinishedQuest;
import com.cavetale.quest.database.SQLPlayerMemory;
import com.cavetale.quest.database.SQLPlayerQuest;
import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.objective.Objective;
import com.cavetale.quest.quest.Quest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.logging.Level;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import static com.cavetale.quest.QuestPlugin.questPlugin;

@Getter
@RequiredArgsConstructor
public final class Session {
    private final QuestPlugin plugin;
    private final UUID uuid;
    private final String name;
    private int ticks;
    private boolean enabled;
    private boolean disabled;
    private final Map<String, PlayerQuest> playerQuests = new HashMap<>();
    private final List<FinishedQuest> finishedQuests = new ArrayList<>();
    private final Map<String, SQLPlayerMemory> memories = new HashMap<>();

    public static Session of(Player player) {
        return questPlugin().getSessions().getSessionMap().get(player.getUniqueId());
    }

    public static boolean isEnabled(Player player) {
        final Session session = of(player);
        return session != null && session.enabled;
    }

    public static boolean applyIfEnabled(Player player, Consumer<Session> callback) {
        final Session session = of(player);
        if (session == null || !session.enabled) return false;
        callback.accept(session);
        return true;
    }

    /** Visit matching objectives if the player's session is ready. */
    public static <T extends Objective> void forEachMatchingObjective(
        final Player player,
        final Class<T> type,
        final QuestFilterInput input,
        final BiConsumer<T, PlayerQuest> callback
    ) {
        applyIfEnabled(player, session -> session.forEachMatchingObjective(type, input, callback));
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public void enable() {
        SessionData.load(plugin, uuid).thenAcceptAsync(this::onLoaded, Bukkit.getScheduler().getMainThreadExecutor(plugin))
            .exceptionally(error -> {
                plugin.getLogger().log(Level.SEVERE, "Could not load session for " + uuid, error);
                return null;
            });
    }

    public void disable() {
        enabled = false;
        disabled = true;
        List.copyOf(playerQuests.values()).forEach(PlayerQuest::disable);
        playerQuests.clear();
        finishedQuests.clear();
    }

    public void tick() {
        final boolean flush = ++ticks % 20 == 0;
        for (final PlayerQuest run : List.copyOf(playerQuests.values())) run.tick(flush);
    }

    public boolean startQuest(final Quest quest) {
        if (!enabled || hasActiveQuest(quest)) return false;
        plugin.getLogger().info("[Session] " + name + ": Starting Quest: " + quest.getQuestId());
        final PlayerQuest playerQuest = new PlayerQuest(
            plugin,
            this,
            quest,
            new SQLPlayerQuest(uuid, quest.getQuestId())
        );
        playerQuests.put(quest.getQuestId(), playerQuest);
        playerQuest.start();
        return true;
    }

    public List<PlayerQuest> getActiveQuests() {
        return playerQuests.values().stream().filter(PlayerQuest::isActive).toList();
    }

    /** Visit each active run whose current objective has the given type and whose filters match. */
    public <T extends Objective> void forEachMatchingObjective(
        final Class<T> type,
        final QuestFilterInput input,
        final BiConsumer<T, PlayerQuest> callback
    ) {
        for (final PlayerQuest run : getActiveQuests()) {
            // An earlier callback can end another run in this snapshot.
            if (!run.isActive()) continue;
            final Objective objective = run.getCurrentObjective();
            if (type.isInstance(objective) && run.getQuest().accepts(input) && objective.accepts(input)) {
                callback.accept(type.cast(objective), run);
            }
        }
    }

    public PlayerQuest getPlayerQuest(final Quest quest) {
        return getPlayerQuest(quest.getQuestId());
    }

    public PlayerQuest getPlayerQuest(final String questId) {
        final PlayerQuest run = playerQuests.get(questId);
        return run != null && run.isActive() ? run : null;
    }

    public boolean hasActiveQuest(final Quest quest) {
        return playerQuests.containsKey(quest.getQuestId());
    }

    void remove(final PlayerQuest run) {
        playerQuests.remove(run.getQuest().getQuestId(), run);
    }

    public boolean hasCompletedQuest(Quest quest) {
        for (FinishedQuest finishedQuest : finishedQuests) {
            if (
                Objects.equals(finishedQuest.getQuestId(), quest.getQuestId())
                && finishedQuest.getOutcome() == QuestOutcome.COMPLETED
            ) {
                return true;
            }
        }
        return false;
    }

    public boolean hasActiveOrCompletedQuest(Quest quest) {
        return hasActiveQuest(quest) || hasCompletedQuest(quest);
    }

    private void onLoaded(final SessionData data) {
        if (disabled) return;
        for (final SQLFinishedQuest row : data.finishedQuests()) {
            final FinishedQuest finishedQuest = new FinishedQuest(row);
            finishedQuests.add(finishedQuest);
        }
        for (final SQLPlayerMemory row : data.memories()) {
            memories.put(row.getName(), row);
        }
        for (final SQLPlayerQuest row : data.playerQuests()) {
            final Quest quest = plugin.getQuests().getQuest(uuid, row.getQuestId());
            if (quest == null) continue;
            playerQuests.putIfAbsent(quest.getQuestId(), new PlayerQuest(plugin, this, quest, row));
        }
        final List<PlayerQuest> restored = List.copyOf(playerQuests.values());
        enabled = true;
        restored.forEach(PlayerQuest::enable);
        plugin.getLogger().info(
            "Loaded profile of " + name
            + " quests:" + playerQuests.size()
            + " finished:" + finishedQuests.size()
            + " memories:" + memories.size()
        );
    }

    public void storeMemory(String key, String value) {
        final SQLPlayerMemory row = new SQLPlayerMemory(uuid, key, value);
        memories.put(key, row);
        plugin.getDatabase().getDatabase().saveAsync(row, i -> { });
    }

    public void storeMemory(String key, String value, Duration expiry) {
        final SQLPlayerMemory row = new SQLPlayerMemory(uuid, key, value, Date.from(Instant.now().plus(expiry)));
        memories.put(key, row);
        plugin.getDatabase().getDatabase().saveAsync(row, i -> { });
    }

    public boolean hasMemory(String key) {
        return getMemoryRow(key) != null;
    }

    private SQLPlayerMemory getMemoryRow(final String key) {
        final SQLPlayerMemory row = memories.get(key);
        if (row != null && row.getExpiry() != null && row.getExpiry().getTime() <= System.currentTimeMillis()) {
            memories.remove(key);
            return null;
        }
        return row;
    }

    public String getMemory(String key) {
        final SQLPlayerMemory row = getMemoryRow(key);
        if (row == null) return null;
        return row.getValue();
    }

    public int getMemoryAsInt(String key, int defaultValue) {
        final SQLPlayerMemory row = getMemoryRow(key);
        if (row == null) return defaultValue;
        try {
            return Integer.parseInt(row.getValue());
        } catch (IllegalArgumentException iae) {
            return defaultValue;
        }
    }
}
