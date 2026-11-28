package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import java.util.function.Predicate;

public class ClickBlockObjective extends Objective {
    public ClickBlockObjective(final int amount, final Predicate<QuestFilterInput> filter) {
        super(amount, filter);
    }

    public ClickBlockObjective(final int amount) {
        super(amount);
    }

    @Override
    public String getDescriptionTemplate() {
        return "Click blocks (<progress>/<amount>)";
    }
}
