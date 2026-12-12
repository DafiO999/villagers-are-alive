# Villagers Are Alive!

A lightweight Minecraft mod for **Fabric** and **NeoForge**, built for every release from **1.21 to 1.21.11** and **26.1 to 26.3**, by **BuildWithoutReason**. Licensed under the [MIT license](LICENSE).

Villagers have persistent personalities, children play and imitate, and village life occasionally responds to the world around it. Reactions are brief and depend on context, personality, familiarity, chance, and cooldowns.

## Install

Use the shared `villagers-are-alive-1.21.x-1.2.0.jar` for Minecraft 1.21–1.21.11 or `villagers-are-alive-26.x-1.2.0.jar` for Minecraft 26.1–26.3. Each works with both Fabric and NeoForge. Put one JAR in your instance or server's `mods` folder. If you use a per-version JAR, match both the loader and Minecraft version in its filename.

| Minecraft | Java | Fabric | NeoForge |
| --- | --- | --- | --- |
| 1.21, 1.21.1 … 1.21.11 | 21+ | Fabric Loader 0.16.14+ | The NeoForge line for that version (21.0 for 1.21, 21.1 for 1.21.1 [21.1.200+], … 21.11 for 1.21.11) |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3 | 25+ | Fabric Loader 0.19.3+ | The NeoForge line for that version (26.1.0, 26.1.1, 26.1.2, 26.2.0, 26.3.0) |

**Fabric API is not required.** Each JAR declares the Minecraft versions it supports so the loader can check compatibility.

Install on the server for multiplayer gameplay, or in your client instance for singleplayer. Clients may also install it to see the small custom baby crouching pose. The server handles every gameplay decision; clients without the mod still see vanilla navigation, jumps, head turns, unhappy animations, particles and sounds. No custom network protocol, registries, assets, or world generation are required.

Existing villagers receive their personality automatically. No new chunks or villages are needed. Removing the mod leaves ordinary vanilla villagers; its saved data is namespaced under `VillagersAlive`. Villagers saved by 1.0.0 load unchanged.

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

Each personality is defined in [Personality.java](common/src/main/java/com/buildwithoutreason/villagersalive/data/Personality.java) as a personal-space distance, a sociability multiplier and a set of traits such as `DISAPPROVES_OF_NOISE`, `SHY` or `GENEROUS`. Behaviors check traits, never personality names.

### Seeing a personality

Crouch and look at a villager within six blocks to see a short burst of particles above its head. This works even while it is working, but not while it sleeps. There is no text or label; the particle is the hint.

| Personality | Particle |
| --- | --- |
| Friendly | Hearts |
| Grumpy | Angry clouds |
| Curious | Enchanting glyphs |
| Timid | Water splashes |
| Playful | Music notes |
| Serious | Electric sparks |
| Social | Green sparkles |
| Lonely | Falling drops |

## Behaviors

| Area | Implemented behavior |
| --- | --- |
| Baby imitation | Copies player jumps, crouching and changes in gaze. Nearby babies may join jump/crouch imitation. |
| Baby attention | Occasionally follows players for a few seconds. Repeated interactions can draw a baby closer. |
| Child play | Children chase, choose short nearby play destinations and jump; playful adults can join them. |
| Exploration | Children investigate dropped items and nearby animals and occasionally wander. Monsters are never a curiosity: a visible monster within eight blocks counts as danger, and one farther away is ignored. |
| Learning | Children watch adults and glance toward their profession's nearby job site. This is an observational gesture, not simulated work or job acquisition. |
| Village mentors | After three lessons with the same adult who has a workstation, a child remembers them as its mentor. The child sometimes follows that adult or pauses with them near their workstation. After growing up, it still seeks out the same villager for a greeting. |
| Danger | Frightened children seek a nearby adult when that adult is farther from the threat, or retreat. Vanilla panic always takes priority. |
| Player activities | Personality-dependent reactions to jumping, sneaking, sustained staring, following, sprinting, dropped items, building and mining. |
| Bell ringing | Repeated ringing can draw an annoyed or interested head turn. Vanilla alarm behavior continues. |
| Violence and help | Witnesses can become fearful or disapproving. Attacking a villager causes temporary distrust. Hurting a mob that is actively targeting a villager can earn familiarity. Damage that nobody caused, such as falls, fire or cacti, is not treated as an attack. |
| Village life | Brief conversations, personality compatibility, disagreements about play, shared curiosity, group reactions, following and small gatherings. |
| Adults and children | Supervision, approaching frightened children, joining play, and interrupting disruptive play according to personality. Protective behavior does not add combat AI. |
| Ambient details | Passing glances, head turns, observing activity, short pauses between routes, disapproving head shakes, personal-space preferences and occasional changes of destination. |
| Relationships | Conversations build affinity on both sides; disagreements erode it. Friends seek each other out and may talk even when a personality would usually keep to itself. Rivals skip conversations, and grumpy or serious rivals shake their heads at each other. Each villager remembers a bounded number of neighbors. |
| Village events | Villagers dance to jukebox music, react to nearby fireworks, and may gather near the bell in the evening. Friends may visit the spot where a villager died. |
| Returning players | Villagers welcome familiar players after a long absence, honor Heroes of the Village, and remember the player who cured them. Children carry close player friendships into adulthood. |
| Familiarity over time | A player loses one point of familiarity for each full `familiarityDecayTicks` they stay away (two in-game days by default). Distrust still expires separately. |
| Weather | Thunder startles babies and timid villagers (babies may run to an adult); grumpy villagers grumble at the sky. Children and playful villagers jump about in the rain. |
| Time of day | Children and playful villagers may cheer once around sunrise. Timid villagers glance around nervously at dusk. |
| Pets, golems and traders | Children chase nearby cats and follow iron golems for a few seconds. Curious and social villagers walk over to greet wandering traders, grumpy and serious ones eye them warily, and children tag along behind them. |
| Expressions | Vanilla particles and villager sounds accompany some reactions: hearts near familiar players, sparkles between friends, a "no" and an angry cloud when disapproving, splashes when startled, chatter during conversations, notes and a cheer at sunrise. Controlled by `PARTICLES` and `SOUNDS`. |
| Gifts (opt-in) | With `GIFTS` enabled, a friendly, playful or social villager may walk over and toss a flower or apple to a player whose familiarity has reached `giftFamiliarity`, at most once per `giftCooldownTicks` per player. Gifts are never emeralds, trade items or anything villagers collect themselves. Off by default. |

A follow usually lasts at most **five seconds**. Default actions last **two to five seconds**, with an additional **eight to twenty seconds** of cooldown. An action also ends if its target leaves, becomes invalid, or vanilla AI needs the villager. Nearby players do not guarantee a reaction.

The optional client crouching pose uses the server's vanilla sneaking flag and adds no gameplay logic. Disable `SNEAK_ANIMATION` on clients if another mod controls villager poses.

## Configuration

The first launch creates **`config/villagersalive.json`** in the Minecraft instance or server directory. Saved edits apply within about five seconds, without a restart, while villagers are loaded. An edit that is not valid JSON is logged and ignored; the previous settings stay active. A complete example is in [config/villagersalive.example.json](config/villagersalive.example.json).

| Setting | Default | Purpose |
| --- | --- | --- |
| `enabled` | `true` | Master switch. Saved personalities and memory remain intact. |
| `reloadOnChange` | `true` | Applies edits to the file without a restart. |
| `observationIntervalTicks` | `40` | Base observation interval, plus up to 25% jitter to spread load fairly; minimum 20 ticks. Defaults to about 2–2.5 seconds. |
| `maxDecisionsPerTick` | `8` | Maximum scheduled observation attempts per server level per tick. |
| `maxSimultaneousInteractionsPerVillage` | `4` | Maximum ongoing mod actions in a local village-sized neighborhood. Zero prevents ongoing actions. |
| `villageInteractionRadius` | `48` | Radius in blocks used for the interaction cap. Uses actual distance, including across chunk boundaries. |
| `maxTrackedPlayersPerVillager` | `8` | Bounded player memories. Least recently seen entries are evicted. |
| `maxRelationshipsPerVillager` | `8` | Bounded villager relationships. Least recently seen neighbors are forgotten first. |
| `observationDistance` | `16` | Maximum player/event observation distance. Local creature/item/social scans use at most 12 blocks. |
| `reactionChance` | `0.18` | Chance for an ordinary reaction when an eligible observation is made. |
| `interactionChance` | `0.12` | Base chance for village interactions; modified by personality. |
| `minCooldownTicks`, `maxCooldownTicks` | `160`, `400` | Additional randomized cooldown after a behavior. |
| `maxBehaviorDurationTicks` | `120` | Hard duration ceiling for an individual action. |
| `distrustDurationTicks` | `12000` | Temporary distrust duration: ten minutes of world time. |
| `familiarityDecayTicks` | `48000` | Absence that costs one point of familiarity (two in-game days). Disable `FAMILIARITY_DECAY` to keep familiarity forever. |
| `welcomeBackTicks` | `24000` | Minimum absence before a familiar player can get a welcome-back greeting. |
| `giftFamiliarity` | `40` | Familiarity a player needs before a generous villager may give a gift. |
| `giftCooldownTicks` | `24000` | Minimum time between gifts from one villager to one player. |
| `personalityWeights` | All `1` | Relative weights. Zero excludes a personality. All zero falls back to uniform selection. |
| `behaviors` | All `true` except `GIFTS` | Individual behavior switches, listed below. |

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
PLAYER_APPROACH       FAMILIARITY_DECAY      RELATIONSHIPS
PARTICLES             SOUNDS                 PERSONALITY_HINTS
WEATHER_REACTIONS     TIME_REACTIONS         PET_PLAY
GOLEM_FOLLOWING       TRADER_REACTIONS       JUKEBOX_DANCING
FIREWORK_REACTIONS    WELCOME_BACK           RAID_HEROES
CURE_GRATITUDE        CHILDHOOD_FRIENDS      MOURNING
EVENING_GATHERINGS    VILLAGE_MENTORS        GIFTS (off by default)
```

Related switches compose: child learning requires both `ADULT_IMITATION` and `LEARNING`; group imitation requires `BABY_IMITATION` too. `DESTINATION_CHANGES` controls mod-created movement, while `EVENT_HEAD_TURNS` and `PAUSE_TO_WATCH` control observation gestures. Specific behavior switches still apply. `SNEAK_ANIMATION` is a client visual setting.

`VILLAGE_MENTORS` controls mentor bonds, lessons, following, and greetings. Lessons also use `ADULT_IMITATION` and `LEARNING`. The bond survives saving and growing up, and a former student greets their mentor at most once per 24,000 world ticks.

Familiarity grows at most once per minute of ordinary visible visits. Deliberate interactions have their own one-second spam guard. Three recent interactions attract children's attention. Familiarity and distrust are stored separately from vanilla reputation, and distrust expires in world ticks, including after a save/reload.

Unknown or missing switches use their defaults, so `GIFTS` stays off unless it is set to `true`. `PLAYER_APPROACH` controls friendly and lonely villagers walking over to players; in 1.0.0 that was part of `OBSERVE_ACTIVITIES`. Numeric settings are clamped to safe ranges. Invalid JSON is logged and preserved; that launch uses safe defaults. Lower `reactionChance` and `interactionChance` for quieter villages. Raise `observationIntervalTicks` or lower the decision and interaction limits for busy servers.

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

The Gradle wrapper is included. Gradle itself runs on Java 25; Gradle toolchains select Java 21 for 1.21.x targets and Java 25 for 26.x targets, downloading them if needed. Run from the project directory (on Windows use `gradlew.bat`):

```bash
./gradlew dist
```

```bash
./gradlew gameTests smokeTests
```

`dist` builds all 34 JARs, runs the unit tests and collects everything into `dist/`: the JARs under `dist/mods/`, plus the example configuration, README, license and CurseForge files. To work on a few targets at a time, which is much faster, limit the build to particular Minecraft versions or loaders:

```bash
./gradlew dist gameTests -Ptargets=1.21.1,26.3 -Ploaders=fabric
```

Individual tasks are named after the target, for example `:fabric:1.21.11:runGameTestServer`, `:neoforge:26.2:build` or `:fabric:1.21.1:runSmokeServer`.

- **Unit tests** (33, run on every Fabric target by `build`) cover personality distribution and traits, configuration validation, opt-in defaults and preservation, bounded memories and relationships, familiarity decay, gift cooldowns, distrust expiry, and NBT persistence, including loading older saves and remembering mentors.
- **Game tests** (22, run on every Fabric and NeoForge target by `gameTests`) run real servers to check the mixins, entity save/load, events, interaction limits, behavior cancellation, and social behaviors such as baby imitation, friendship, and mentorship. The test bodies live once in `common/src/gametest`; `fabric/src/gametest` and `neoforge/src/gametest` register them with each loader's API. Each test runs alone in its own batch, because villagers hear each other's events from 64 blocks away, and its villagers make this mod's decisions only when the test asks for one.
- **Smoke tests** (`smokeTests`) boot each Fabric server far enough to initialize its settings, without starting a world.

Neither test server accepts the Minecraft EULA. Graphical animation appearance and natural long-term village pacing still benefit from playtesting in the intended modpack.

To inspect saved data with operator permissions:

```mcfunction
/data get entity @e[type=minecraft:villager,sort=nearest,limit=1] VillagersAlive
```

### Releases

Run `./gradlew distShared` to build the two shared JARs for CurseForge. Find them in `dist-shared/mods/` alongside the release notes in `dist-shared/`.

[.github/workflows/build.yml](.github/workflows/build.yml) builds and tests every Minecraft version in parallel on each push. Pushing a tag such as `v1.2.0` that matches `mod_version` in `gradle.properties` also creates a GitHub release with all 34 JARs and the example configuration attached.

## Development

| Path | Contents |
| --- | --- |
| `common/src/main` | All gameplay code, mixins and the shared resources. |
| `common/src/test`, `common/src/gametest` | Unit tests and loader-independent game tests. |
| `fabric/src`, `neoforge/src` | Loader entry points, metadata templates and game-test registration. |
| `versions/<minecraft>/version.properties` | One build target per Minecraft version: Java version, Fabric API (tests only), NeoForge version and range. |
| `buildSrc` | The source preprocessor. |

### Version-specific code

Shared sources are copied into each target's `build/preprocessed/` folder and resolved line by line before compiling:

```java
//#if MC >= 1.21.5
//$ return !villager.getVillagerData().profession().is(VillagerProfession.NONE);
//#else
return villager.getVillagerData().getProfession() != VillagerProfession.NONE;
//#endif
```

Lines in the selected branch lose their `//$ ` prefix; other branches become blank lines, so compiler errors keep their original line numbers. Conditions can compare `MC` with `>=`, `>`, `<=`, `<`, `==` or `!=`, test `FABRIC` or `NEOFORGE`, and combine terms with `!`, `&&` and `||`. Write the 1.21.1 branch as plain code so editors still understand the file.

Most differences are kept in [compat/Compat.java](common/src/main/java/com/buildwithoutreason/villagersalive/compat/Compat.java), [compat/Nbt.java](common/src/main/java/com/buildwithoutreason/villagersalive/compat/Nbt.java) and [TestCompat.java](common/src/gametest/java/com/buildwithoutreason/villagersalive/tests/TestCompat.java). The rest are imports of classes that moved in 1.21.11 or 26.2, plus mixin signatures. These are the API changes the mod depends on:

| From | Change |
| --- | --- |
| 1.21.2 | `LivingEntity.hurt` became `hurtServer`; villager models receive a render state. |
| 1.21.5 | NBT getters return optionals; professions became registry holders; game tests are registry-based. |
| 1.21.6 | Entities save through `ValueOutput` and `ValueInput` instead of `CompoundTag`. |
| 1.21.11 | `Villager`, `VillagerProfession`, `Zombie` and `VillagerModel` moved packages; `ResourceLocation` became `Identifier`. |
| 26.1 | Minecraft ships unobfuscated (Fabric targets use the non-remapping Loom plugin) and requires Java 25; day time comes from the world clock. |
| 26.2 | Entity type constants moved from `EntityType` to `EntityTypes`. |

### Adding a Minecraft version

1. Create `versions/<minecraft>/version.properties` by copying the nearest version, then set the Fabric API, NeoForge version and NeoForge range.
2. Run `./gradlew dist gameTests smokeTests -Ptargets=<minecraft>`.
3. Fix whatever fails with a directive, preferably in one of the compat classes.
4. Check the mixin targets against that version's Minecraft classes. In particular, the client-only model mixin is not exercised by the server tests.

### Adding a behavior

1. Add a switch to [Feature.java](common/src/main/java/com/buildwithoutreason/villagersalive/config/Feature.java). Pass `false` to the constructor to make it opt-in. Existing config files gain it automatically.
2. If personalities should differ, add a trait to [Personality.java](common/src/main/java/com/buildwithoutreason/villagersalive/data/Personality.java) and list it on the relevant personalities.
3. Add the logic to the matching stage in `behavior/`. [BehaviorEngine](common/src/main/java/com/buildwithoutreason/villagersalive/behavior/BehaviorEngine.java) runs fear first, then events, players, world, social and ambient; the first stage that starts something ends the decision. Start every action through `Actions.start` or `Actions.watch`, which enforce cooldowns, interaction limits and vanilla priority.
4. If the behavior saves data, extend `VillagerState.write`/`read`, raise `DATA_VERSION` and add a migration unit test.
5. Add a game test to `VillageTests.ALL` and register it in both adapters, in a batch of its own. On Fabric that also takes an empty test environment in `fabric/src/gametest/resources/data/villagersalive_tests/test_environment/`. Then update this README, the example configuration and the release notes.

The build uses Mojang's mappings with [Fabric Loom](https://docs.fabricmc.net/develop/loom/) and [NeoForge ModDevGradle](https://github.com/neoforged/ModDevGradle). No Architectury runtime, networking framework or configuration library is needed.
