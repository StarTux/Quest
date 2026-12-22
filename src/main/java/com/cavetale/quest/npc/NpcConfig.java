package com.cavetale.quest.npc;

import com.cavetale.quest.config.SpawnLocationConfig;
import com.cavetale.quest.config.SpeechBubbleConfig;
import com.cavetale.quest.util.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;

/**
 * One entry in npcs.yml.
 *
 * @param entityType the type of a living entity
 * @param texture the base64 skin texture for mannequins, or null
 * @param displayName the name, or null
 * @param scale the entity scale
 * @param location the fixed spot
 * @param dialogue one speech bubble per message, may be empty
 * @param command the console command, or null
 */
record NpcConfig(
    EntityType entityType,
    String texture,
    Component displayName,
    double scale,
    SpawnLocationConfig location,
    List<SpeechBubbleConfig> dialogue,
    String command
) {
    /**
     * Parse one entry.
     *
     * @throws IllegalArgumentException if the entry is invalid
     */
    static NpcConfig load(final ConfigurationSection section) {
        final EntityType entityType = EntityType.valueOf(section.getString("EntityType", "MANNEQUIN").toUpperCase(Locale.ROOT));
        if (!entityType.isAlive() || !entityType.isSpawnable()) {
            throw new IllegalArgumentException("Not a spawnable living entity: " + entityType);
        }
        final String displayName = section.getString("DisplayName");
        return new NpcConfig(
            entityType,
            section.getString("Texture"),
            displayName != null ? Text.parseMiniMessage(displayName) : null,
            section.getDouble("Scale", 1.0),
            loadLocation(section.getConfigurationSection("Location")),
            loadDialogue(section.getStringList("Dialogue")),
            section.getString("Command")
        );
    }

    private static SpawnLocationConfig loadLocation(final ConfigurationSection section) {
        if (section == null) throw new IllegalArgumentException("Missing Location");
        for (final String key : List.of("World", "X", "Y", "Z")) {
            if (!section.isSet(key)) throw new IllegalArgumentException("Missing Location." + key);
        }
        return new SpawnLocationConfig(
            null, // any server
            section.getString("World"),
            section.getDouble("X"),
            section.getDouble("Y"),
            section.getDouble("Z"),
            (float) section.getDouble("Yaw"),
            (float) section.getDouble("Pitch")
        );
    }

    private static List<SpeechBubbleConfig> loadDialogue(final List<String> messages) {
        final List<SpeechBubbleConfig> result = new ArrayList<>();
        for (final String message : messages) {
            result.add(SpeechBubbleConfig.ofMiniMessage(message));
        }
        if (!result.isEmpty()) result.getLast().setFinalUserPrompt();
        return result;
    }
}
