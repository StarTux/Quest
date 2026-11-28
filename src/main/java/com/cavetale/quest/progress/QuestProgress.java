package com.cavetale.quest.progress;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

public final class QuestProgress {
    @Getter @Setter private int currentObjectiveIndex;
    private transient Runnable onChange;
    private final Map<Integer, ObjectiveProgress> objectives = new HashMap<>();

    public void onChange(final Runnable listener) {
        onChange = listener;
    }

    public ObjectiveProgress getObjectiveProgress(final int index) {
        final ObjectiveProgress state = objectives.computeIfAbsent(index, unused -> new ObjectiveProgress());
        state.onChange(onChange);
        return state;
    }

    public ObjectiveProgress getCurrentObjectiveProgress() {
        return getObjectiveProgress(currentObjectiveIndex);
    }
}
