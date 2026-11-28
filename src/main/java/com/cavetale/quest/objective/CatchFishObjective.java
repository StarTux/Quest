package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import java.util.function.Predicate;

public class CatchFishObjective extends Objective {
    public CatchFishObjective(final int amount, final Predicate<QuestFilterInput> filter) {
        super(amount, filter);
    }

    public CatchFishObjective(final int amount) {
        super(amount);
    }

    @Override
    public String getDescriptionTemplate() {
        return "Catch fish (<progress>/<amount>)";
    }
}
