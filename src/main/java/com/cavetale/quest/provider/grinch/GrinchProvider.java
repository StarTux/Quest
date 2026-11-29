package com.cavetale.quest.provider.grinch;

import com.cavetale.core.connect.NetworkServer;
import com.cavetale.core.event.hud.PlayerHudEvent;
import com.cavetale.core.event.hud.PlayerHudPriority;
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
import com.cavetale.quest.entity.data.EntityProfileData;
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
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;

@RequiredArgsConstructor
public final class GrinchProvider implements Listener {
    static final String WORLD = "christmas2026";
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
    private final Map<Integer, Quest> days = new TreeMap<>();

    public void enable() {
        GrinchCalendar.create().forEach((day, objectives) -> {
            if (objectives.stream().anyMatch(objective -> objective.getSite().getPoints().isEmpty())) return;
            final Quest quest = new Quest("grinch_2026_day_" + day,
                                         input -> input.player() != null && inWorld(input.player()),
                                         objectives.toArray(Objective[]::new));
            if (plugin.getQuests().enableQuest(quest)) days.put(day, quest);
        });
        for (final GrinchSite site : GrinchSite.values()) {
            if (site.getEntityType() == null) continue;
            if (site == GrinchSite.KIDS) {
                for (final GrinchSled.Course course : site.getCourses()) {
                    final EntityInstance kid = createNpc(site, course.start(), course.downhillYaw());
                    final GrinchSled sled = new GrinchSled(course, kid);
                    plugin.getEntities().enableEntityInstance(sled.createBoat());
                }
            } else {
                for (final Vec3i point : site.getPoints()) {
                    plugin.getEntities().enableEntityInstance(createNpc(site, point, site.getYaw()));
                }
            }
        }
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getPluginManager().registerEvents(new GrinchListener(plugin), plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, this::serve, 1L, 20L);
    }

    static boolean inWorld(final Player player) {
        return WORLD.equals(player.getWorld().getName());
    }

    static int unlockedDay(final LocalDate date) {
        return (int) Math.clamp(ChronoUnit.DAYS.between(FIRST_DAY, date) + 1L, 0L, 25L);
    }

    private void serve() {
        final World world = Bukkit.getWorld(WORLD);
        if (world == null || days.isEmpty()) return;
        final int unlocked = NetworkServer.BETA.isThisServer() ? 25 : unlockedDay(LocalDate.now(SERVER_OFFSET));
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

    private EntityInstance createNpc(final GrinchSite site, final Vec3i point, final float yaw) {
        final EntityConfig config = new EntityConfig(site.getEntityType());
        config.setDisplayName(text(site.getDisplayName()));
        config.protectFromDamage();
        config.addEntityData(entity -> {
            if (entity instanceof Mob mob) mob.setAware(false);
            return true;
        });
        if (site != GrinchSite.KIDS) {
            config.addEntityBehavior(new EntityLookAtPlayerBehavior(1));
            config.addEntityBehavior(new EntityRevertBehavior(2));
        }
        config.addEntityTrigger(new EntityTrigger() {
            @Override
            public void onPlayerClick(final EntityInstance npc, final Player player) {
                final QuestFilterInput input = new QuestFilterInput().player(player).entity(npc.getSpawnedEntity())
                    .itemStack(player.getInventory().getItemInMainHand());
                Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
                    if (objective.getSite() != site) return;
                    if (objective.getAction() == GrinchObjective.Action.TALK) {
                        final long visit = run.getObjectiveVisit();
                        speak(player, npc, objective.getLines(), site.getDefaultDialogue(), () -> {
                            if (player.isOnline() && inWorld(player) && run.getObjectiveVisit() == visit) objective.credit(run, point);
                        });
                    }
                    if (objective.getAction() == GrinchObjective.Action.NPC && objective.getAcceptsItem().test(input.itemStack())) {
                        objective.credit(run, point);
                    }
                });
                if (site.getDefaultDialogue() != null) {
                    speak(player, npc, List.of(), site.getDefaultDialogue(), null);
                }
            }
        });
        if (site.getTexture() != null) {
            config.addEntityData(new EntityProfileData(site.getTexture(), null));
        }
        if (site.getEntityData() != null) {
            site.getEntityData().forEach(config::addEntityData);
        }
        final SpawnLocationConfig spawn = new SpawnLocationConfig(
            (NetworkServer) null,
            WORLD,
            point.x + 0.5,
            point.y + site.getAscent(),
            point.z + 0.5,
            yaw,
            site.getPitch()
        );
        final EntityInstance npc = new EntityInstance(config, spawn, Viewership.global());
        npc.setCustomData(site);
        site.getNpcs().put(point, npc);
        return npc;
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
        plugin.getScripts().enableScript(new Script(script, Viewership.single(player)));
    }

    /** Call on the server thread when the player wins the day 24 game at this map point. */
    public static void onMinigameWon(final Player player, final Vec3i gamePoint) {
        final QuestFilterInput input = new QuestFilterInput().player(player);
        Session.forEachMatchingObjective(player, GrinchObjective.class, input, (objective, run) -> {
            if (objective.getAction() == GrinchObjective.Action.MINIGAME) objective.credit(run, gamePoint);
        });
    }

    @EventHandler
    private void onHud(final PlayerHudEvent event) {
        final Player player = event.getPlayer();
        if (!inWorld(player)) return;
        Session.applyIfEnabled(player, session -> {
            for (final PlayerQuest run : session.getActiveQuests()) {
                final Objective objective = run.getCurrentObjective();
                final GrinchObjective.ArrowTarget arrow = objective.getCustomData(GrinchObjective.ArrowTarget.class);
                if (arrow == null) continue;
                final Location target = arrow.resolve(run);
                final Component title;
                if (target != null && player.getWorld().equals(target.getWorld())) {
                    final Location here = player.getLocation();
                    final double bearing = Math.toDegrees(Math.atan2(here.getX() - target.getX(), target.getZ() - here.getZ()));
                    final int sector = Math.floorMod((int) Math.round((bearing - here.getYaw()) / 45.0), 8);
                    title = textOfChildren(
                        ARROWS.get(sector),
                        Component.space(),
                        objective.getDescription(run)
                    );
                } else {
                    title = objective.getDescription(run);
                }
                final float fraction = (float) run.getCurrentObjectiveProgress().getCount() / objective.getAmount();
                event.bossbar(PlayerHudPriority.HIGH, title, BossBar.Color.GREEN, BossBar.Overlay.PROGRESS, fraction);
                return;
            }
        });
    }
}
