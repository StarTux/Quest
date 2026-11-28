package com.cavetale.quest.objective;

import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.session.PlayerQuest;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import static net.kyori.adventure.text.minimessage.MiniMessage.miniMessage;

@Getter
public class Objective {
    private final int amount;
    @Getter(AccessLevel.NONE)
    private final Predicate<QuestFilterInput> filter;

    @Getter(AccessLevel.NONE)
    private final Map<Class<?>, Object> customData = new HashMap<>();

    /** Provider metadata shared by all runs of this objective. */
    public final <T> void setCustomData(final Class<T> type, final T value) {
        customData.put(type, type.cast(value));
    }

    public final <T> T getCustomData(final Class<T> type) {
        return type.cast(customData.get(type));
    }

    public Objective(final int amount, final Predicate<QuestFilterInput> filter) {
        if (amount < 1) throw new IllegalArgumentException("Expected positive objective amount");
        this.amount = amount;
        this.filter = filter;
    }

    public Objective(final int amount) {
        this(amount, input -> true);
    }

    public Objective() {
        this(1);
    }

    /**
     * Filter the quest input for listeners.
     */
    public boolean accepts(final QuestFilterInput input) {
        return filter.test(input);
    }

    /**
     * Set up resources shared by all players using this objective. Called when the
     * quest is registered and again when its definition is reloaded.
     */
    public void enable() { }

    /**
     * Release the shared resources acquired by {@link #enable()} when quest
     * definitions are unloaded for a reload or plugin shutdown.
     */
    public void disable() { }

    /**
     * Set up this objective for one active run. Called when the player reaches
     * the objective and when a saved run resumes here. Use the current progress
     * to restore any per-player entities or UI.
     */
    public void activateForPlayer(final PlayerQuest run) { }

    /**
     * Release resources acquired by {@link #activateForPlayer(PlayerQuest)}
     * when the run changes objectives, ends, or its session unloads. A logout
     * or reload can be followed by activation on the same saved objective.
     */
    public void deactivateForPlayer(final PlayerQuest run) { }

    public void tick(final PlayerQuest run) { }

    /**
     * Raw description in MiniMessage format.
     */
    public String getDescriptionTemplate() {
        return "<progress>/<amount>";
    }

    /**
     * Describe this objective.
     */
    public Component getDescription(final PlayerQuest run) {
        return miniMessage().deserialize(
            getDescriptionTemplate(),
            Placeholder.unparsed("progress", Integer.toString(run.getCurrentObjectiveProgress().getCount())),
            Placeholder.unparsed("amount", Integer.toString(amount))
        );
    }

    public final void addProgress(final PlayerQuest run, final int value) {
        if (!run.isActive() || run.getCurrentObjective() != this || value <= 0) return;
        final int count = (int) Math.min(amount, (long) run.getCurrentObjectiveProgress().getCount() + value);
        run.getCurrentObjectiveProgress().setCount(count);
        if (count == amount) run.completeObjective();
    }
}
