# Villagers Are Alive!

A lightweight Minecraft **1.21.1** mod for **Fabric** and **NeoForge**, by **BuildWithoutReason**. Licensed under the [MIT license](LICENSE).

Villagers have persistent personalities, children play and imitate, and village life occasionally responds to the world around it. Reactions are brief and depend on context, personality, familiarity, chance, and cooldowns.

## Install

Requires **Java 21 or newer** and Minecraft **1.21.1**. Choose the JAR matching your loader:

- `villagers-are-alive-fabric-1.21.1-1.0.0.jar`: Fabric Loader **0.16.14+**. **Fabric API is not required**.
- `villagers-are-alive-neoforge-1.21.1-1.0.0.jar`: NeoForge **21.1.200+**, below 21.2. Built and tested with **21.1.265**.

Put one JAR in your instance or server's `mods` folder. Install on the server for multiplayer gameplay, or in your client instance for singleplayer. Clients may also install it to see the small custom baby crouching pose. The server handles every gameplay decision; clients without the mod still see vanilla navigation, jumps, head turns and unhappy animations. No custom network protocol, registries, assets, or world generation are required.

Existing villagers receive their personality automatically. No new chunks or villages are needed. Removing the mod leaves ordinary vanilla villagers; its saved data is namespaced under `VillagersAlive`.

## Personalities

Each villager receives one weighted random personality, saved with the entity. Children keep their assigned personality when they grow up. Changing distribution weights affects newly assigned villagers, not existing personalities.

| Personality | Behavior during available free time |
| --- | --- |
| Friendly | Approaches players, notices helpful players and initiates conversations. |
| Grumpy | Disapproves of disturbances, retreats from prolonged staring, and dislikes noisy play. |
| Curious | Watches player activity, inspects dropped items, and joins shared points of interest. |
| Timid | Keeps more personal space, avoids strangers and sudden running, and retreats from crowds. |
| Playful | Joins children in brief running and jumping games. |
| Serious | Keeps its work schedule and may disapprove of disruptive behavior during free time. |
| Social | Initiates interactions more often and helps form temporary gatherings. |
| Lonely | Prefers solitary wandering, but responds to familiar players and repeated attention. |

Personalities never alter professions, trading offers, gossip, discounts or vanilla trading reputation.

## Behaviors

| Area | Implemented behavior |
| --- | --- |
| Baby imitation | Copies player jumps, crouching and changes in gaze. Nearby babies may join jump/crouch imitation. |
| Baby attention | Occasionally follows players for a few seconds. Repeated interactions can draw a baby closer. |
| Child play | Children chase, choose short nearby play destinations and jump; playful adults can join them. |
| Exploration | Children investigate dropped items and nearby creatures and occasionally wander. |
| Learning | Children watch adults and glance toward their profession's nearby job site. This is an observational gesture, not simulated work or job acquisition. |
| Danger | Frightened children seek a nearby adult when that adult is farther from the threat, or retreat. Vanilla panic always takes priority. |
| Player activities | Personality-dependent reactions to jumping, sneaking, sustained staring, following, sprinting, dropped items, building and mining. |
| Bell ringing | Repeated ringing can draw an annoyed or interested head turn. Vanilla alarm behavior continues. |
| Violence and help | Witnesses can become fearful or disapproving. Attacking a villager causes temporary distrust. Hurting a mob that is actively targeting a villager can earn familiarity. |
| Village life | Brief conversations, personality compatibility, disagreements about play, shared curiosity, group reactions, following and small gatherings. |
| Adults and children | Supervision, approaching frightened children, joining play, and interrupting disruptive play according to personality. Protective behavior does not add combat AI. |
| Ambient details | Passing glances, head turns, observing activity, short pauses between routes, disapproving head shakes, personal-space preferences and occasional changes of destination. |

A follow usually lasts at most **five seconds**. Default actions last **two to five seconds**, with an additional **eight to twenty seconds** of cooldown. An action also ends if its target leaves, becomes invalid, or vanilla AI needs the villager. Nearby players do not guarantee a reaction.

The optional client crouching pose uses the server's vanilla sneaking flag and adds no gameplay logic. Disable `SNEAK_ANIMATION` on clients if another mod controls villager poses.

## Configuration

The first launch creates **`config/villagersalive.json`** in the Minecraft instance or server directory. Edit it while stopped, then restart. A complete example is in [config/villagersalive.example.json](config/villagersalive.example.json).

| Setting | Default | Purpose |
| --- | --- | --- |
| `enabled` | `true` | Master switch. Saved personalities and memory remain intact. |
| `observationIntervalTicks` | `40` | Base observation interval, plus up to 25% jitter to spread load fairly; minimum 20 ticks. Defaults to about 2–2.5 seconds. |
| `maxDecisionsPerTick` | `8` | Maximum scheduled observation attempts per server level per tick. |
| `maxSimultaneousInteractionsPerVillage` | `4` | Maximum ongoing mod actions in a local village-sized neighborhood. Zero prevents ongoing actions. |
| `villageInteractionRadius` | `48` | Radius in blocks used for the interaction cap. Uses actual distance, including across chunk boundaries. |
| `maxTrackedPlayersPerVillager` | `8` | Bounded player memories. Least recently seen entries are evicted. |
| `observationDistance` | `16` | Maximum player/event observation distance. Local creature/item/social scans use at most 12 blocks. |
| `reactionChance` | `0.18` | Chance for an ordinary reaction when an eligible observation is made. |
| `interactionChance` | `0.12` | Base chance for village interactions; modified by personality. |
| `minCooldownTicks`, `maxCooldownTicks` | `160`, `400` | Additional randomized cooldown after a behavior. |
| `maxBehaviorDurationTicks` | `120` | Hard duration ceiling for an individual action. |
| `distrustDurationTicks` | `12000` | Temporary distrust duration: ten minutes of world time. |
| `personalityWeights` | All `1` | Relative weights. Zero excludes a personality. All zero falls back to uniform selection. |
| `behaviors` | All `true` | Individual behavior switches, listed below. |

All keys in `behaviors` use uppercase enum names. Set any to `false`:

```text
BABY_IMITATION         BABY_FOLLOWING         ATTENTION_SEEKING
CHILD_PLAY            GROUP_IMITATION        BABY_CURIOSITY
BABY_FEAR             ADULT_IMITATION        BABY_WANDERING
JUMP_REACTIONS        SNEAK_REACTIONS        STARE_REACTIONS
FOLLOW_REACTIONS      RUN_REACTIONS          ITEM_REACTIONS
BUILD_REACTIONS       BELL_REACTIONS         ATTACK_REACTIONS
HELP_REACTIONS        CONVERSATIONS          COMPATIBILITY
DISAGREEMENTS         SHARED_CURIOSITY       GROUP_REACTIONS
PERSONAL_SPACE        VILLAGER_FOLLOWING     GATHERINGS
SUPERVISION           PROTECTION            DISCIPLINE
ADULT_PLAY            SEEK_SAFETY           LEARNING
CHILD_DISTURBANCE     FAMILIARITY            DISTRUST
AMBIENT_GLANCES       EVENT_HEAD_TURNS       OBSERVE_ACTIVITIES
PAUSE_TO_WATCH        HEAD_SHAKING           EVENT_GATHERINGS
DESTINATION_CHANGES   ADULT_WANDERING        SNEAK_ANIMATION
```

Related switches compose: child learning requires both `ADULT_IMITATION` and `LEARNING`; group imitation requires `BABY_IMITATION` too. `DESTINATION_CHANGES` controls mod-created movement, while `EVENT_HEAD_TURNS` and `PAUSE_TO_WATCH` control observation gestures. Specific behavior switches still apply. `SNEAK_ANIMATION` is a client visual setting.

Familiarity grows at most once per minute of ordinary visible visits. Deliberate interactions have their own one-second spam guard. Three recent interactions attract children's attention. Familiarity and distrust are stored separately from vanilla reputation, and distrust expires in world ticks, including after a save/reload.

Unknown or missing switches use defaults. Numeric settings are clamped to safe ranges. Invalid JSON is logged and preserved; that launch uses safe defaults. Lower `reactionChance` and `interactionChance` for quieter villages. Raise `observationIntervalTicks` or lower the decision and interaction limits for busy servers.

## Performance and compatibility

- One shared implementation, two loader entry points. No added runtime libraries or Fabric API requirement.
- Idle per-tick work is a few state/scheduling checks. Nearby entity scans are staggered and globally budgeted; no world-wide entity scans, chunk loads, block searches, async world access or custom pathfinder.
- Each scheduled observation uses one local entity query, reused by all behavior branches. At most 24 visible neighboring villagers are retained for social decisions.
- Active actions update at ten-tick intervals and only repath at most once per second. Villager/player memories, nearby event queues and active interaction bookkeeping are bounded.
- Events expire after ten seconds; repeated building/jumping activity is coalesced. Per-level bookkeeping uses weak keys and never retains the level through its values.
- The interaction cap counts ongoing actors within a configurable radius, rather than relying on generated village IDs or village-wide entity searches. Dense overlapping settlements share that local budget.
- Vanilla `WORK`, `REST`, panic, raids, hiding, trading, breeding, hostile sensors and existing walk targets take priority. Ambient navigation uses the vanilla navigator, and any replacement vanilla path wins. The mod does not replace the villager Brain or write its walk-target memories.
- Other mods that replace villager classes/Brains or modify the same mixin targets may need compatibility testing. There is no hard performance guarantee for every modpack; headless tests verify logic, not large-server tick-time benchmarks.

## Build and verify

The Gradle wrapper is included. A suitable Java 21 JDK is selected/downloaded with Gradle toolchains. Run from the project directory:

```powershell
.\gradlew.bat dist
.\gradlew.bat :neoforge:runGameTestServer
.\gradlew.bat :fabric:runSmokeServer
```

On Linux/macOS use `./gradlew` instead. `dist/` contains both installable JARs, the example configuration, README and license. Individual builds and source JARs are under `fabric/build/libs/` and `neoforge/build/libs/`.

`build` runs 14 unit tests covering distributions, zero weights, configuration validation and preservation, bounded memory, attention throttling, distrust expiry and NBT migration/persistence. `:neoforge:runGameTestServer` runs real Minecraft tests of mixins, entity save/load, migration, damage and bell events, mining/interactions, spatial interaction limits, behavior cancellation, and baby imitation. Test sources and structures are excluded from release JARs.

The Fabric smoke task bootstraps the server and initializes settings, without starting a world or accepting the Minecraft EULA. The NeoForge game-test task uses Minecraft's automated test server. Graphical animation appearance and natural long-term village pacing still benefit from playtesting in the intended modpack.

To inspect saved personality data with operator permissions:

```mcfunction
/data get entity @e[type=minecraft:villager,sort=nearest,limit=1] VillagersAlive
```

The build uses Mojang's mappings with [Fabric Loom](https://docs.fabricmc.net/develop/loom/) and [NeoForge ModDevGradle](https://github.com/neoforged/ModDevGradle). No Architectury runtime, networking framework or configuration library is needed.
