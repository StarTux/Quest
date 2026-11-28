package com.cavetale.quest.event;

import com.cavetale.quest.quest.Quest;
import com.cavetale.quest.session.PlayerQuest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** Fired after a completed run is archived and removed from the player's active quests. */
@Getter
@RequiredArgsConstructor
public final class QuestCompleteEvent extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final PlayerQuest playerQuest;
    /** True for the player's first completion of this quest ID. */
    private final boolean firstCompletion;

    public Quest getQuest() {
        return playerQuest.getQuest();
    }

    public String getQuestId() {
        return getQuest().getQuestId();
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
