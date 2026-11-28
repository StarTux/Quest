package com.cavetale.quest;

import com.cavetale.quest.command.QuestAdminCommand;
import com.cavetale.quest.command.QuestCommand;
import com.cavetale.quest.database.Database;
import com.cavetale.quest.entity.Entities;
import com.cavetale.quest.objective.ObjectiveListener;
import com.cavetale.quest.quest.Quests;
import com.cavetale.quest.script.Scripts;
import com.cavetale.quest.session.Sessions;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class QuestPlugin extends JavaPlugin {
    private static QuestPlugin instance;
    private final QuestCommand questCommand = new QuestCommand(this);
    private final QuestAdminCommand questAdminCommand = new QuestAdminCommand(this);
    private final Database database = new Database(this);
    private final Quests quests = new Quests(this);
    private final Sessions sessions = new Sessions(this);
    private final Entities entities = new Entities(this);
    private final Scripts scripts = new Scripts(this);

    public QuestPlugin() {
        instance = this;
    }

    @Override
    public void onEnable() {
        questAdminCommand.enable();
        questCommand.enable();
        database.enable();
        entities.enable();
        scripts.enable();
        sessions.enable();
        Bukkit.getScheduler().runTaskTimer(this, this::tick, 1L, 1L);
        Bukkit.getPluginManager().registerEvents(new ObjectiveListener(), this);
    }

    @Override
    public void onDisable() {
        sessions.disable();
        quests.disable();
        scripts.disable();
        entities.disable();
        database.disable();
    }

    public static QuestPlugin questPlugin() {
        return instance;
    }

    public void reloadQuests() {
        sessions.unload();
        quests.unload();
        quests.load();
        sessions.load();
    }

    private void tick() {
        entities.tick();
        sessions.tick();
        scripts.tick();
    }
}
