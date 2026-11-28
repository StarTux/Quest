package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import java.util.function.Predicate;

public class ConsumeItemObjective extends Objective {
    public ConsumeItemObjective(final int amount, final Predicate<QuestFilterInput> filter) {
        super(amount, filter);
    }

    public ConsumeItemObjective(final int amount) {
        super(amount);
    }

    @Override
    public String getDescriptionTemplate() {
        return "Consume items (<progress>/<amount>)";
    }
}
