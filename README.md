# Quest

Register Java quest definitions with `QuestPlugin.questPlugin().getQuests().enableQuest(quest)`. Each definition has an ID and one or more objectives. The provider decides when to call `session.startQuest(quest)`. A player can have several different quests active at once.

Objectives advance in declaration order. Completing the last objective finishes the run. Listen for `QuestCompleteEvent` to react to completion. Use `getPlayerQuest()` to inspect the finished run and `isFirstCompletion()` to distinguish first-time rewards from repeat rewards.

## Built-in objectives

Each objective takes a target count and an optional filter. For example, `new BreakBlockObjective(3, input -> input.block().getType() == Material.DIAMOND_ORE)` counts three diamond ore breaks. Each matching event adds one. All five supply the player to the filter.

| Objective | Event and additional filter facts |
| --- | --- |
| `BreakBlockObjective` | Broken block and main-hand item |
| `ClickBlockObjective` | Main-hand left or right click on a block, with the clicked block and interaction item if present |
| `CatchFishObjective` | Fishing loot, including treasure and junk, with the caught item entity and its stack |
| `ConsumeItemObjective` | Food, drink, or other consumed item stack |
| `KillMobObjective` | Death of a Bukkit mob credited to the player, with the killed mob as the entity |

## Writing an objective

Extend `Objective` and use the `PlayerQuest` passed to its hooks. Objective instances are shared by all players. Keep per-player counters in `run.getCurrentObjectiveProgress()` and transient objects in `run.getCustomData(type, factory)`. Changes made through the progress setters are saved automatically. For counted objectives, call `addProgress(run, amount)` to update the counter and advance when it reaches the target. Override `getDescriptionTemplate()` to describe the objective with MiniMessage and the placeholders `<progress>` and `<amount>`.

`activateForPlayer(run)` runs on objective entry and when a player resumes. Pair it with `deactivateForPlayer(run)` for cleanup. For a delayed action, capture `run.getObjectiveVisit()` when scheduling it and pass that value to `run.completeObjective(visit)` in the callback. This prevents a stale callback from advancing a later objective.

A Bukkit listener can call `Session.forEachMatchingObjective(player, MyObjective.class, input, callback)` to receive each matching objective and active run. If you already have the session, call `session.forEachMatchingObjective(MyObjective.class, input, callback)`. Both quest and objective predicates must match the event. Supply event facts explicitly, for example `new QuestFilterInput().player(player).block(block)`. Combine predicates with `QuestFilter.and(...)`, `QuestFilter.or(...)`, and `QuestFilter.not(...)`. To look up a specific active run directly, use `session.getPlayerQuest(quest)`.

Use `/quest info` to show active objectives and `/questadmin progress <player> <quest> [amount]` to exercise the current objective. `/questadmin reload` restarts registered objectives and reloads online players' saved runs. Quest definitions are registered in Java. Unknown saved IDs are skipped and retained in storage.

## Configured NPCs

`npcs.yml` in the plugin data folder defines NPCs which stand in a fixed spot. Clicking one shows its dialogue, runs a console command, or both. The default file documents every option. Apply changes with `/questadmin reloadnpcs`.
