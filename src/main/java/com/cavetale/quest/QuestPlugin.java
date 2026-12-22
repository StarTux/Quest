package com.cavetale.quest;

import com.cavetale.core.connect.NetworkServer;
import com.cavetale.quest.command.QuestAdminCommand;
import com.cavetale.quest.command.QuestCommand;
import com.cavetale.quest.database.Database;
import com.cavetale.quest.entity.Entities;
import com.cavetale.quest.npc.Npcs;
import com.cavetale.quest.objective.BreakBlockObjective;
import com.cavetale.quest.objective.CatchFishObjective;
import com.cavetale.quest.objective.ClickBlockObjective;
import com.cavetale.quest.objective.ConsumeItemObjective;
import com.cavetale.quest.objective.KillMobObjective;
import com.cavetale.quest.objective.ObjectiveListener;
import com.cavetale.quest.provider.grinch.GrinchProvider;
import com.cavetale.quest.quest.Quest;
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
    private final Npcs npcs = new Npcs(this);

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
        npcs.enable();
        quests.enableQuest(new Quest(
            "dummy",
            new BreakBlockObjective(1),
            new ClickBlockObjective(1),
            new CatchFishObjective(1),
            new ConsumeItemObjective(1),
            new KillMobObjective(1)
        ));
        if (NetworkServer.HUB.isThisServer() || NetworkServer.BETA.isThisServer()) {
            new GrinchProvider(this).enable();
        }
        sessions.enable();
        Bukkit.getPluginManager().registerEvents(new ObjectiveListener(), this);
        Bukkit.getScheduler().runTaskTimer(this, this::tick, 1L, 1L);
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
