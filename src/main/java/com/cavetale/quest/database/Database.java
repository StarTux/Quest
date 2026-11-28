package com.cavetale.quest.database;

import com.cavetale.quest.QuestPlugin;
import com.winthier.sql.SQLDatabase;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class Database {
    private final QuestPlugin plugin;
    private SQLDatabase database;

    public void enable() {
        database = new SQLDatabase(plugin);
        database.registerTables(
            List.of(
                SQLPlayerQuest.class,
                SQLFinishedQuest.class,
                SQLPlayerMemory.class
            )
        );
        database.createAllTables();
    }

    /** Commit the history and remove its active row before announcing completion. */
    public void archive(final SQLPlayerQuest active, final SQLFinishedQuest history) {
        final Connection connection = database.getConnection();
        try {
            connection.setAutoCommit(false);
            try {
                if (database.delete(active) != 1 || database.insert(history) != 1) {
                    throw new SQLException("Could not archive active quest " + active.getId());
                }
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                connection.rollback();
                throw failure;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("Quest archive transaction failed", failure);
        }
    }

    public void disable() {
        database.waitForAsyncTask();
        database.close();
    }
}
