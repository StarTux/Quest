package com.cavetale.quest.session;

import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.database.SQLFinishedQuest;
import com.cavetale.quest.database.SQLPlayerMemory;
import com.cavetale.quest.database.SQLPlayerQuest;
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
import java.util.function.Consumer;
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

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public void enable() {
        plugin.getDatabase().getDatabase().scheduleAsyncTask(this::load);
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

    /**
     * Load data asynchronously and send them to onLoaded.
     */
    private void load() {
        final List<SQLPlayerQuest> questList = plugin.getDatabase().getDatabase()
            .find(SQLPlayerQuest.class)
            .eq("player", uuid)
            .findList();
        final List<SQLFinishedQuest> finishedQuestList = plugin.getDatabase().getDatabase()
            .find(SQLFinishedQuest.class)
            .eq("player", uuid)
            .findList();
        final List<SQLPlayerMemory> memoryList = plugin.getDatabase().getDatabase()
            .find(SQLPlayerMemory.class)
            .eq("player", uuid)
            .findList();
        Bukkit.getScheduler().runTask(plugin, () -> onLoaded(questList, finishedQuestList, memoryList));
    }

    private void onLoaded(final List<SQLPlayerQuest> questRows, final List<SQLFinishedQuest> finishedQuestRows, final List<SQLPlayerMemory> memoryList) {
        if (disabled) return;
        for (SQLFinishedQuest row : finishedQuestRows) {
            final FinishedQuest finishedQuest = new FinishedQuest(row);
            finishedQuests.add(finishedQuest);
        }
        for (SQLPlayerMemory row : memoryList) {
            memories.put(row.getName(), row);
        }
        for (final SQLPlayerQuest row : questRows) {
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
