package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import java.util.function.Predicate;

public class KillMobObjective extends Objective {
    public KillMobObjective(final int amount, final Predicate<QuestFilterInput> filter) {
        super(amount, filter);
    }

    public KillMobObjective(final int amount) {
        super(amount);
    }

    @Override
    public String getDescriptionTemplate() {
        return "Kill mobs (<progress>/<amount>)";
    }
}
