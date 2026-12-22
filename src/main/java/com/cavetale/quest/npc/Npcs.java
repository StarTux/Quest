package com.cavetale.quest.npc;

import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.config.EntityConfig;
import com.cavetale.quest.config.ScriptConfig;
import com.cavetale.quest.config.SpeechBubbleConfig;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.EntityTrigger;
import com.cavetale.quest.entity.behavior.EntityLookAtPlayerBehavior;
import com.cavetale.quest.entity.behavior.EntityRevertBehavior;
import com.cavetale.quest.entity.data.EntityDataScale;
import com.cavetale.quest.entity.data.EntityProfileData;
import com.cavetale.quest.script.Script;
import com.cavetale.quest.viewer.Viewership;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.util.TriState;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;

/**
 * Manager for the stationary NPCs configured in npcs.yml.
 */
@RequiredArgsConstructor
public final class Npcs {
    private static final String FILENAME = "npcs.yml";
    private static final int CLICK_COOLDOWN_TICKS = 20;
    private final QuestPlugin plugin;
    private final List<EntityInstance> instances = new ArrayList<>();
    /** The tick when each player may start another interaction. */
    private final Map<UUID, Integer> cooldowns = new HashMap<>();

    public void enable() {
        if (!new File(plugin.getDataFolder(), FILENAME).exists()) {
            plugin.saveResource(FILENAME, false);
        }
        reload();
    }

    /**
     * Replace all NPCs with the contents of the configuration file.
     * If the file is unreadable, the current NPCs stay. Invalid
     * entries are logged and skipped.
     *
     * @return true if the file was read and all entries are valid
     */
    public boolean reload() {
        final YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(new File(plugin.getDataFolder(), FILENAME));
        } catch (IOException | InvalidConfigurationException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not load " + FILENAME, e);
            return false;
        }
        instances.forEach(plugin.getEntities()::disableEntityInstance);
        instances.clear();
        boolean valid = true;
        for (final String key : yaml.getKeys(false)) {
            final ConfigurationSection section = yaml.getConfigurationSection(key);
            try {
                if (section == null) throw new IllegalArgumentException("Not a section");
                final EntityInstance instance = createInstance(NpcConfig.load(section));
                instances.add(instance);
                plugin.getEntities().enableEntityInstance(instance);
            } catch (RuntimeException e) {
                plugin.getLogger().log(Level.SEVERE, FILENAME + ": Invalid NPC: " + key, e);
                valid = false;
            }
        }
        return valid;
    }

    public int count() {
        return instances.size();
    }

    private EntityInstance createInstance(final NpcConfig npc) {
        final EntityConfig config = new EntityConfig(npc.entityType());
        config.setDisplayName(npc.displayName());
        config.protectFromDamage();
        config.addEntityData(Npcs::makeStationary);
        if (npc.entityType() == EntityType.MANNEQUIN && npc.texture() != null) {
            config.addEntityData(new EntityProfileData(npc.texture(), null));
        }
        config.addEntityData(new EntityDataScale(npc.scale()));
        config.addEntityBehavior(new EntityLookAtPlayerBehavior(1));
        config.addEntityBehavior(new EntityRevertBehavior(2));
        config.addEntityTrigger(new EntityTrigger() {
            @Override
            public void onPlayerClick(final EntityInstance instance, final Player player) {
                click(npc, instance, player);
            }
        });
        return new EntityInstance(config, npc.location(), Viewership.global());
    }

    private static boolean makeStationary(final Entity entity) {
        if (entity instanceof Mob mob) {
            mob.setAware(false);
            mob.setRemoveWhenFarAway(false);
            mob.setDespawnInPeacefulOverride(TriState.FALSE);
        } else if (entity instanceof Mannequin mannequin) {
            mannequin.setImmovable(true);
            mannequin.setDescription(null);
        }
        return true;
    }

    private void click(final NpcConfig npc, final EntityInstance instance, final Player player) {
        if (plugin.getScripts().getScriptOfPlayer(player) != null) return;
        // One right click can fire for both hands, and holding the
        // button repeats it.
        final int now = Bukkit.getCurrentTick();
        cooldowns.values().removeIf(tick -> tick <= now);
        if (cooldowns.putIfAbsent(player.getUniqueId(), now + CLICK_COOLDOWN_TICKS) != null) return;
        final ScriptConfig script = new ScriptConfig();
        for (final SpeechBubbleConfig bubble : npc.dialogue()) {
            script.addEntry(new ScriptConfig.SpeakEntry(true, bubble, instance.getSpeaker()));
        }
        if (npc.command() != null) {
            script.addEntry(new ScriptConfig.RunnableEntry(() -> scheduleCommand(npc.command(), player)));
        }
        plugin.getScripts().enableScript(new Script(script, Viewership.single(player)));
    }

    /**
     * Run the command outside of the script and entity ticks, which
     * it could otherwise modify.
     */
    private void scheduleCommand(final String command, final Player player) {
        final String line = command
            .replace("{player}", player.getName())
            .replace("{uuid}", player.getUniqueId().toString());
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            plugin.getLogger().info("Running NPC command: " + line);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), line);
        });
    }
}
