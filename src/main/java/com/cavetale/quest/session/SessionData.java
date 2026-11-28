package com.cavetale.quest.session;

import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.database.SQLFinishedQuest;
import com.cavetale.quest.database.SQLPlayerMemory;
import com.cavetale.quest.database.SQLPlayerQuest;
import com.winthier.sql.SQLDatabase;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Persisted session data, available independently of the online player lifecycle. */
public record SessionData(List<SQLPlayerQuest> playerQuests, List<SQLFinishedQuest> finishedQuests, List<SQLPlayerMemory> memories) {
    public static CompletableFuture<SessionData> load(final QuestPlugin plugin, final UUID uuid) {
        final SQLDatabase database = plugin.getDatabase().getDatabase();
        return CompletableFuture.supplyAsync(() -> new SessionData(
            database.find(SQLPlayerQuest.class).eq("player", uuid).findList(),
            database.find(SQLFinishedQuest.class).eq("player", uuid).findList(),
            database.find(SQLPlayerMemory.class).eq("player", uuid).findList()
        ), database::scheduleAsyncTask);
    }
}
