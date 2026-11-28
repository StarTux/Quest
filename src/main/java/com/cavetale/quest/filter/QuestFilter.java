package com.cavetale.quest.filter;

import java.util.List;
import java.util.function.Predicate;

/** Combinators for Java-authored quest and objective predicates. */
public final class QuestFilter {
    private QuestFilter() { }

    /** Test in order until a filter fails. An empty conjunction matches. */
    @SafeVarargs
    public static Predicate<QuestFilterInput> and(final Predicate<QuestFilterInput>... filters) {
        final List<Predicate<QuestFilterInput>> predicates = List.of(filters);
        return input -> {
            for (final Predicate<QuestFilterInput> predicate : predicates) {
                if (!predicate.test(input)) return false;
            }
            return true;
        };
    }

    /** Test in order until a filter matches. An empty disjunction fails. */
    @SafeVarargs
    public static Predicate<QuestFilterInput> or(final Predicate<QuestFilterInput>... filters) {
        final List<Predicate<QuestFilterInput>> predicates = List.of(filters);
        return input -> {
            for (final Predicate<QuestFilterInput> predicate : predicates) {
                if (predicate.test(input)) return true;
            }
            return false;
        };
    }

    public static Predicate<QuestFilterInput> not(final Predicate<QuestFilterInput> filter) {
        return filter.negate();
    }
}
