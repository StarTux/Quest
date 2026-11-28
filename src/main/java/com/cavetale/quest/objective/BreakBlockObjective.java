package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import java.util.function.Predicate;

public class BreakBlockObjective extends Objective {
    public BreakBlockObjective(final int amount, final Predicate<QuestFilterInput> filter) {
        super(amount, filter);
    }

    public BreakBlockObjective(final int amount) {
        super(amount);
    }

    @Override
    public String getDescriptionTemplate() {
        return "Break blocks (<progress>/<amount>)";
    }
}
