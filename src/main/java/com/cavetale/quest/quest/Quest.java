package com.cavetale.quest.quest;

import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.objective.Objective;
import java.util.List;
import java.util.function.Predicate;
import lombok.Getter;

public final class Quest {
    @Getter private final String questId;
    @Getter private final List<Objective> objectives;
    private final Predicate<QuestFilterInput> filter;

    public Quest(final String questId, final Objective... objectives) {
        this(questId, input -> true, objectives);
    }

    public Quest(final String questId, final Predicate<QuestFilterInput> filter, final Objective... objectives) {
        this.filter = filter;
        if (questId.isBlank() || objectives.length == 0) throw new IllegalArgumentException("Expected quest id and objectives");
        this.questId = questId;
        this.objectives = List.of(objectives);
    }

    public boolean accepts(final QuestFilterInput input) {
        return filter.test(input);
    }
}
