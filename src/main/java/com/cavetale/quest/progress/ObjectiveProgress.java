package com.cavetale.quest.progress;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;

public final class ObjectiveProgress {
    @Getter private int count;
    private transient Runnable onChange;
    private final Map<String, Integer> integers = new HashMap<>();

    void onChange(final Runnable listener) {
        onChange = listener;
    }

    public void setCount(final int value) {
        count = value;
        if (onChange != null) onChange.run();
    }

    public int getInteger(final String key) {
        return integers.getOrDefault(key, 0);
    }

    public void setInteger(final String key, final int value) {
        integers.put(key, value);
        if (onChange != null) onChange.run();
    }
}
