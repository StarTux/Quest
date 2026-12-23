package com.cavetale.quest.provider.grinch;

import com.cavetale.core.connect.NetworkServer;
import com.cavetale.core.event.hud.PlayerHudEvent;
import com.cavetale.core.event.hud.PlayerHudPriority;
import com.cavetale.core.event.item.PlayerReceiveItemsEvent;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.Mytems;
import com.cavetale.quest.QuestPlugin;
import com.cavetale.quest.config.EntityConfig;
import com.cavetale.quest.config.ScriptConfig;
import com.cavetale.quest.config.SpawnLocationConfig;
import com.cavetale.quest.config.SpeechBubbleConfig;
import com.cavetale.quest.entity.EntityInstance;
import com.cavetale.quest.entity.EntityTrigger;
import com.cavetale.quest.entity.behavior.EntityLookAtPlayerBehavior;
import com.cavetale.quest.entity.behavior.EntityRevertBehavior;
import com.cavetale.quest.entity.data.EntityDataScale;
import com.cavetale.quest.entity.data.EntityProfileData;
import com.cavetale.quest.event.QuestCompleteEvent;
import com.cavetale.quest.filter.QuestFilterInput;
import com.cavetale.quest.objective.Objective;
import com.cavetale.quest.quest.Quest;
import com.cavetale.quest.script.Script;
import com.cavetale.quest.session.PlayerQuest;
import com.cavetale.quest.session.Session;
import com.cavetale.quest.viewer.Viewership;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;

@RequiredArgsConstructor
public final class GrinchProvider implements Listener {
    static final String WORLD = "christmas2026";
    private static final int FINAL_DAY = 25;
    /** Console command for finishing the final day, without the slash. %player% is the player name. Blank runs nothing. */
    private static final String FINAL_COMMAND = "kite member AdventCalendar2026 %player%";
    private static final LocalDate FIRST_DAY = LocalDate.of(2026, 12, 1);
    private static final ZoneOffset SERVER_OFFSET = ZoneOffset.ofHours(-11);
    private static final List<Mytems> ARROWS = List.of(
        Mytems.ARROW_UP,
        Mytems.TURN_RIGHT,
        Mytems.ARROW_RIGHT,
        Mytems.ARROW_DOWN,
        Mytems.ARROW_DOWN,
        Mytems.ARROW_DOWN,
        Mytems.ARROW_LEFT,
        Mytems.TURN_LEFT
    );
    private final QuestPlugin plugin;
    private final NavigableMap<Integer, Quest> days = new TreeMap<>();

    public void enable() {
        GrinchCalendar.create().forEach((day, objectives) -> {
            if (objectives.stream().anyMatch(objective -> !objective.isConfigured())) return;
            final Quest quest = new Quest("grinch_2026_day_" + day,
                                         input -> input.player() != null && inWorld(input.player()),
                                         objectives.toArray(Objective[]::new));
            if (plugin.getQuests().enableQuest(quest)) days.put(day, quest);
        });
        for (final GrinchCharacter character : GrinchCharacter.values()) {
            if (character.targetCount() == 0) continue;
            final EntityInstance npc = createNpc(character);
            final GrinchSled.Course course = character.getCourse();
            plugin.getEntities().enableEntityInstance(course == null ? npc : new GrinchSled(course, npc).createBoat(character));
        }
        enableVisitor();
        enableVillagers();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getPluginManager().registerEvents(new GrinchListener(plugin), plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, this::serve, 1L, 20L);
    }

    static boolean inWorld(final Player player) {
        return WORLD.equals(player.getWorld().getName());
    }

    static int unlockedDay(final LocalDate date) {
        return (int) Math.clamp(ChronoUnit.DAYS.between(FIRST_DAY, date) + 1L, 0L, FINAL_DAY);
    }

    private void serve() {
        final World world = Bukkit.getWorld(WORLD);
        if (world == null || days.isEmpty()) return;
        final int unlocked = NetworkServer.BETA.isThisServer() ? FINAL_DAY : unlockedDay(LocalDate.now(SERVER_OFFSET));
        for (final Player player : world.getPlayers()) {
            Session.applyIfEnabled(player, session -> {
                if (days.values().stream().anyMatch(session::hasActiveQuest)) return;
                for (final Map.Entry<Integer, Quest> entry : days.entrySet()) {
                    if (entry.getKey() > unlocked) break;
                    if (session.hasCompletedQuest(entry.getValue())) continue;
                    session.startQuest(entry.getValue());
                    break;
                }
            });
        }
    }

    private void enableVisitor() {
        final SpawnLocationConfig spawn = new SpawnLocationConfig(
            NetworkServer.HUB,
            "spawn",
            256.78, 62.00, 272.14,
            0f, 0f
        );
        final String texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzRmNGIzYjQ4NzkwNWEwZjA5NjYzMmQxODM1MmNmNGNkNjc3MGI4ZWExMmMwMWZiYTdiMGE2NzQ2MjI0YTE2NCJ9fX0=";
        final double scale = 1.25;
        final List<String> dialogue = List.of(
            "Ho ho ho. <red>Merry Christmas</red>!",
            "Enter this <green>portal</green> to enter <gold>Whoville</gold> and find <red>one new adventure every day</red> until Christmas!"
        );
        final EntityConfig config = new EntityConfig(EntityType.MANNEQUIN);
        config.setDisplayName(text("Santa", NamedTextColor.RED));
        config.protectFromDamage();
        if (!texture.isBlank()) config.addEntityData(new EntityProfileData(texture, null));
        config.addEntityData(new EntityDataScale(scale));
        config.addEntityBehavior(new EntityLookAtPlayerBehavior(1));
        config.addEntityBehavior(new EntityRevertBehavior(2));
        config.addEntityTrigger(new EntityTrigger() {
            @Override
            public void onPlayerClick(final EntityInstance npc, final Player player) {
                if (!dialogue.isEmpty()) speak(player, npc, dialogue, null, null);
            }
        });
        plugin.getEntities().enableEntityInstance(new EntityInstance(config, spawn, Viewership.global()));
    }

    private void enableVillagers() {
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        for (final Vec3i point : GrinchVillagers.SPAWN_POINTS) {
            final EntityConfig config = new EntityConfig(EntityType.MANNEQUIN);
            config.setDisplayName(text("Who Villager", NamedTextColor.GREEN));
            config.protectFromDamage();
            if (!GrinchVillagers.SKINS.isEmpty()) {
                final String skin = GrinchVillagers.SKINS.get(random.nextInt(GrinchVillagers.SKINS.size()));
                config.addEntityData(new EntityProfileData(skin, null));
            }
            final String line = GrinchVillagers.DIALOGUE.get(random.nextInt(GrinchVillagers.DIALOGUE.size()));
            final GrinchWanderBehavior wandering = new GrinchWanderBehavior(GrinchVillagers.WANDER_RANGE, GrinchVillagers.WANDER_SPEED, true);
            config.addEntityBehavior(wandering);
            config.addEntityTrigger(new EntityTrigger() {
                @Override
                public void onPlayerClick(final EntityInstance npc, final Player player) {
                    speak(player, npc, List.of(line), null, null);
                }
            });
            final SpawnLocationConfig spawn = new SpawnLocationConfig(null, WORLD, point.x + 0.5, point.y, point.z + 0.5);
            final EntityInstance npc = new EntityInstance(config, spawn, Viewership.global());
            npc.setCustomData(wandering);
            plugin.getEntities().enableEntityInstance(npc);
        }
    }

    private EntityInstance createNpc(final GrinchCharacter character) {
        final EntityConfig config = new EntityConfig(character.getEntityType());
        config.setDisplayName(character.getDisplayName());
        config.protectFromDamage();
        config.addEntityData(entity -> {
            if (entity instanceof Mob mob) mob.setAware(false);
            return true;
        });
        final GrinchWanderBehavior skating;
        if (character == GrinchCharacter.SKATER_1 || character == GrinchCharacter.SKATER_2 || character == GrinchCharacter.SKATER_3) {
            skating = new GrinchWanderBehavior(6.0, 0.18, false);
            config.addEntityBehavior(skating);
        } else {
            skating = null;
        }
        if (skating == null && character.getCourse() == null) {
            config.addEntityBehavior(new EntityLookAtPlayerBehavior(1));
            config.addEntityBehavior(new EntityRevertBehavior(2));
        }
        config.addEntityTrigger(new EntityTrigger() {
            @Override
            public void onPlayerClick(final EntityInstance npc, final Player player) {
                final QuestFilterInput input = new QuestFilterInput().player(player).entity(npc.getSpawnedEntity())
                    .itemStack(player.getInventory().getItemInMainHand());
                Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
                    if (!objective.getTargets().contains(character)) return;
                    if (objective.getAction() == GrinchObjective.Action.TALK) {
                        final long visit = run.getObjectiveVisit();
                        final List<String> lines = objective.getLines().isEmpty() ? previousDialogue(run, character, input) : objective.getLines();
                        speak(player, npc, lines, character.getDefaultDialogue(), () -> {
                            if (player.isOnline() && inWorld(player) && run.getObjectiveVisit() == visit) objective.credit(run, character);
                        });
                    }
                    if (objective.getAction() == GrinchObjective.Action.SNOWBALL_SUPPLY) {
                        PlayerReceiveItemsEvent.receiveItems(player, List.of(ItemStack.of(Material.SNOWBALL, 3)));
                        objective.credit(run, character);
                    }
                    if (objective.getAction() == GrinchObjective.Action.NPC) {
                        switch (character) {
                        case GrinchCharacter.REINDEER_1:
                        case GrinchCharacter.REINDEER_2:
                        case GrinchCharacter.REINDEER_3:
                            player.playSound(player, Sound.ITEM_GOAT_HORN_SOUND_0, 1f, 1f);
                            break;
                        case GrinchCharacter.MOUNTAIN_GOAT_1:
                        case GrinchCharacter.MOUNTAIN_GOAT_2:
                        case GrinchCharacter.MOUNTAIN_GOAT_3:
                            player.playSound(player, Sound.ENTITY_SHEEP_SHEAR, 1f, 1f);
                            break;
                        default: break;
                        }
                        objective.credit(run, character);
                    }
                });
                if (plugin.getScripts().getScriptOfPlayer(player) != null) return;
                final List<String> lines = previousDialogue(player, character, input);
                if (!lines.isEmpty() || character.getDefaultDialogue() != null) {
                    speak(player, npc, lines, character.getDefaultDialogue(), null);
                }
            }
        });
        if (character.getTexture() != null) {
            config.addEntityData(new EntityProfileData(character.getTexture(), null));
        }
        character.getEntityData().forEach(config::addEntityData);
        final SpawnLocationConfig spawn = new SpawnLocationConfig(
            (NetworkServer) null,
            WORLD,
            character.getX(),
            character.getY(),
            character.getZ(),
            character.getYaw(),
            0f
        );
        final EntityInstance npc = new EntityInstance(config, spawn, Viewership.global());
        npc.setCustomData(character);
        if (skating != null) npc.setCustomData(skating);
        character.setNpc(npc);
        return npc;
    }

    private List<String> previousDialogue(final Player player, final GrinchCharacter character, final QuestFilterInput input) {
        final Session session = Session.of(player);
        if (session == null || !session.isEnabled()) return List.of();
        for (final Quest quest : days.descendingMap().values()) {
            final PlayerQuest run = session.getPlayerQuest(quest);
            if (run == null || !run.getQuest().accepts(input)) continue;
            final List<String> lines = previousDialogue(run, character, input);
            if (!lines.isEmpty()) return lines;
        }
        return List.of();
    }

    private List<String> previousDialogue(final PlayerQuest run, final GrinchCharacter character, final QuestFilterInput input) {
        final List<Objective> objectives = run.getQuest().getObjectives();
        for (int index = run.getProgress().getCurrentObjectiveIndex() - 1; index >= 0; index -= 1) {
            if (objectives.get(index) instanceof GrinchObjective objective
                && objective.getAction() == GrinchObjective.Action.TALK
                && objective.getTargets().contains(character)
                && !objective.getLines().isEmpty()
                && objective.accepts(input)) {
                return objective.getLines();
            }
        }
        return List.of();
    }

    private void speak(final Player player, final EntityInstance npc, final List<String> questLines,
                       final String defaultDialogue, final Runnable onFinish) {
        if (plugin.getScripts().getScriptOfPlayer(player) != null) return;
        final ScriptConfig script = new ScriptConfig();
        final List<String> lines = questLines.isEmpty() && defaultDialogue != null ? List.of(defaultDialogue) : questLines;
        for (int i = 0; i < lines.size(); i++) {
            final SpeechBubbleConfig bubble = SpeechBubbleConfig.ofMiniMessage(lines.get(i));
            if (i + 1 == lines.size()) bubble.setFinalUserPrompt();
            script.addEntry(new ScriptConfig.SpeakEntry(true, bubble, npc.getSpeaker()));
        }
        if (onFinish != null) script.addEntry(new ScriptConfig.RunnableEntry(onFinish));
        final Script dialogue = new Script(script, Viewership.single(player));
        plugin.getScripts().enableScript(dialogue);
        final GrinchWanderBehavior movement = npc.getCustomData(GrinchWanderBehavior.class);
        if (movement != null && !dialogue.isDisabled()) movement.pauseForDialogue(dialogue);
    }

    @EventHandler
    private void onQuestComplete(final QuestCompleteEvent event) {
        if (event.getQuest() == days.get(FINAL_DAY)) {
            if (FINAL_COMMAND.isBlank()) return;
            final String command = FINAL_COMMAND.replace("%player%", event.getPlayerQuest().getSession().getName());
            plugin.getLogger().info("Final Grinch quest complete: " + command);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }

    @EventHandler
    private void onHud(final PlayerHudEvent event) {
        final Player player = event.getPlayer();
        if (!inWorld(player)) return;
        Session.applyIfEnabled(player, session -> {
            for (final Map.Entry<Integer, Quest> day : days.entrySet()) {
                final PlayerQuest run = session.getPlayerQuest(day.getValue());
                if (run == null) continue;
                final Objective objective = run.getCurrentObjective();
                final GrinchObjective.ArrowTarget arrow = objective.getCustomData(GrinchObjective.ArrowTarget.class);
                final Location target = arrow != null ? arrow.resolve(run) : null;
                Component direction = Component.empty();
                if (target != null && player.getWorld().equals(target.getWorld())) {
                    final Location here = player.getLocation();
                    final double bearing = Math.toDegrees(Math.atan2(here.getX() - target.getX(), target.getZ() - here.getZ()));
                    final int sector = Math.floorMod((int) Math.round((bearing - here.getYaw()) / 45.0), 8);
                    direction = textOfChildren(ARROWS.get(sector), Component.space());
                }
                final Component title = textOfChildren(
                    text("Day " + day.getKey() + " ", NamedTextColor.RED, TextDecoration.BOLD),
                    direction,
                    objective.getDescription(run)
                );
                final float fraction = (float) run.getCurrentObjectiveProgress().getCount() / objective.getAmount();
                event.bossbar(PlayerHudPriority.HIGH, title, BossBar.Color.GREEN, BossBar.Overlay.PROGRESS, fraction);
                return;
            }
            for (final Map.Entry<Integer, Quest> day : days.descendingMap().entrySet()) {
                if (!session.hasCompletedQuest(day.getValue())) continue;
                final Component title = textOfChildren(
                    text("Day " + day.getKey(), NamedTextColor.RED, TextDecoration.BOLD),
                    text(" Complete!", NamedTextColor.WHITE)
                );
                event.bossbar(PlayerHudPriority.HIGH, title, BossBar.Color.GREEN, BossBar.Overlay.PROGRESS, 1f);
                return;
            }
        });
    }
}
