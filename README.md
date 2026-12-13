<h1 align="center">Villagers Are Alive!</h1>

<p align="center">
  Villagers with lasting personalities, children who play and learn, and villages that notice you, the weather and each other. Subtle, server-side, and vanilla at heart.
</p>

<p align="center">
  <a href="https://github.com/DafiO999/villagers-are-alive/actions/workflows/build.yml"><img alt="Build" src="https://github.com/DafiO999/villagers-are-alive/actions/workflows/build.yml/badge.svg"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/villagers-are-alive"><img alt="CurseForge" src="https://img.shields.io/badge/CurseForge-download-F16436?logo=curseforge&logoColor=white"></a>
  <img alt="Minecraft 1.20.1 – 26.3" src="https://img.shields.io/badge/Minecraft-1.20.1%20%E2%80%93%2026.3-62B47A">
  <img alt="Fabric, Forge and NeoForge" src="https://img.shields.io/badge/loader-Fabric%20%7C%20Forge%20%7C%20NeoForge-E68C37">
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>

<p align="center">
  <img src="images/screenshots/jukebox-listeners.jpg" alt="Four villagers and a child gathered around a jukebox playing music in a village" width="100%">
</p>

Every villager gets one of eight personalities and keeps it for life. Children copy you, chase each other and follow a mentor around the village. Adults talk, make friends and rivals, keep an eye on the children, and remember who helped them and who didn't. Reactions are brief and occasional, so villages feel lived in without getting in your way.

Vanilla stays in charge: work, sleep, trading, panic and raids always come first, and personalities never touch professions, trades or prices. Existing villagers get a personality automatically, no new world needed, and removing the mod leaves ordinary vanilla villagers.

<table>
  <tr>
    <td><img src="images/screenshots/village-afternoon.jpg" alt="Villagers by the well of a plains village next to a lake in the late afternoon"></td>
    <td><img src="images/screenshots/friendly-hello.jpg" alt="A friendly villager walking up close to the player"></td>
  </tr>
  <tr>
    <td><img src="images/screenshots/children-playing.jpg" alt="Two village children playing together by a house door"></td>
    <td><img src="images/screenshots/child-exploring.jpg" alt="A village child exploring between houses and flower boxes"></td>
  </tr>
</table>

## Features

### Personalities

Each villager receives one weighted random personality, saved with the entity. Children keep theirs when they grow up.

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

Crouch and look at a villager within six blocks to see a short burst of particles above its head that hints at its personality. There is no text or label; the particle is the hint.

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

### Behaviors

| Area | What villagers do |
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

A follow usually lasts at most **five seconds**. Actions last **two to five seconds**, followed by **eight to twenty seconds** of cooldown. An action also ends if its target leaves or vanilla needs the villager. A nearby player never guarantees a reaction.

## Download

Get the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/villagers-are-alive/files/all) or from this repository's [Releases](https://github.com/DafiO999/villagers-are-alive/releases). Pick the jar for your Minecraft version and mod loader: [Fabric](https://fabricmc.net/), [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/).

| Minecraft | Fabric | Forge | NeoForge | Java |
|---|:---:|:---:|:---:|:---:|
| 1.20.1 | ✓ (Loader 0.16.14+) | ✓ (47) | | 17 |
| 1.21.1 | ✓ (Loader 0.16.14+) | ✓ (52) | ✓ (21.1.200+) | 21 |
| 26.1.2 | ✓ (Loader 0.19.3+) | ✓ (64) | ✓ (26.1.2) | 25 |
| 26.2 | ✓ (Loader 0.19.3+) | ✓ (65) | ✓ (26.2) | 25 |
| 26.3 | ✓ (Loader 0.19.3+) | ✓ (66) | ✓ (26.3) | 25 |

Every jar is for one Minecraft version and one mod loader, named `villagersalive-<version>+mc<minecraft>-<loader>.jar`, for example `villagersalive-<version>+mc26.3-fabric.jar`. Each declares exactly its Minecraft version, so the mod loader refuses to load it on any other. Up to 1.2.0 the mod came as two jars, one for Minecraft 1.21 to 1.21.11 and one for 26.x, each for Fabric and NeoForge. Since then it targets the same Minecraft versions and loaders as [Better World Generation](https://github.com/DafiO999/minecraftbetterworldgen): 1.20.1, 1.21.1, 26.1.2, 26.2 and 26.3.

Fabric API is not required.

## Usage

Put the jar in the `mods` folder of your instance or server. On a server, the server makes every decision, and players can join without the mod; with it installed on their client they also see the small crouching pose of baby villagers.

Saved data lives under `VillagersAlive` in each villager. To look at it with operator permissions:

```mcfunction
/data get entity @e[type=minecraft:villager,sort=nearest,limit=1] VillagersAlive
```

### Configuration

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

## Compatibility

Villagers Are Alive! works in single player and on dedicated servers, needs nothing but its mod loader, and adds no blocks, items, registries or network messages.

Vanilla `WORK`, `REST`, panic, raids, hiding, trading, breeding, hostile sensors and existing walk targets take priority. Ambient navigation uses the vanilla navigator, and any replacement vanilla path wins. The mod does not replace the villager Brain or write its walk-target memories. Mods that replace villager classes or Brains, or change the same methods, may need testing together.

### Performance

- Idle per-tick work is a few state/scheduling checks. Nearby entity scans are staggered and globally budgeted; no world-wide entity scans, chunk loads, block searches, async world access or custom pathfinder.
- Each scheduled observation uses one local entity query, reused by all behavior branches. At most 24 visible neighboring villagers are retained for social decisions.
- Active actions update at ten-tick intervals and only repath at most once per second. Villager/player memories, nearby event queues and active interaction bookkeeping are bounded.
- Events expire after ten seconds; repeated building/jumping activity is coalesced. Per-level bookkeeping uses weak keys and never retains the level through its values.
- The interaction cap counts ongoing actors within a configurable radius, rather than relying on generated village IDs or village-wide entity searches. Dense overlapping settlements share that local budget.
- There is no hard performance guarantee for every modpack: the automated tests check behavior, not tick times on large servers.

## Building from source

You need Java 17, 21 and 25; Gradle runs on Java 25 and downloads missing toolchains. The Gradle wrapper is included.

```bash
./gradlew build
```

```bash
./gradlew releaseJars
```

```bash
./gradlew :fabric:26.3:runClient -Ptargets=26.3 -Ploaders=fabric
```

`build` compiles every target and runs the unit tests. `releaseJars` copies one jar per Minecraft version and loader to `build/release/`. Limit any task to some Minecraft versions or one loader with `-Ptargets=1.21.1,26.3` and `-Ploaders=fabric`, which is much faster.

### Project layout

| Path | Contents |
| --- | --- |
| `common/src/main` | All gameplay code, mixins and the shared resources. |
| `common/src/test`, `common/src/gametest` | Unit tests and loader-independent game tests. |
| `fabric/src`, `forge/src`, `neoforge/src` | Loader entry points, metadata templates and game-test registration. |
| `versions/<minecraft>/version.properties` | One Minecraft version: the loaders it is built for, Java version, Fabric API (tests only), and each loader's version and range. |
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

Lines in the selected branch lose their `//$ ` prefix; other branches become blank lines, so compiler errors keep their original line numbers. Conditions can compare `MC` with `>=`, `>`, `<=`, `<`, `==` or `!=`, test `FABRIC`, `FORGE` or `NEOFORGE`, and combine terms with `!`, `&&` and `||`. Write the 1.21.1 branch as plain code so editors still understand the file.

Most differences are kept in [compat/Compat.java](common/src/main/java/com/buildwithoutreason/villagersalive/compat/Compat.java), [compat/Nbt.java](common/src/main/java/com/buildwithoutreason/villagersalive/compat/Nbt.java) and [TestCompat.java](common/src/gametest/java/com/buildwithoutreason/villagersalive/tests/TestCompat.java). The rest are imports of classes that moved in 1.21.11 or 26.2, plus mixin signatures. These are the API changes the mod depends on:

| From | Change |
| --- | --- |
| 1.21 | Jukeboxes play songs through `JukeboxSongPlayer`; items keep data in components; Java 21. |
| 1.21.2 | `LivingEntity.hurt` became `hurtServer`; villager models receive a render state. |
| 1.21.5 | NBT getters return optionals; professions became registry holders; game tests are registry-based. |
| 1.21.6 | Entities save through `ValueOutput` and `ValueInput` instead of `CompoundTag`. |
| 1.21.11 | `Villager`, `VillagerProfession`, `Zombie` and `VillagerModel` moved packages; `ResourceLocation` became `Identifier`. |
| 26.1 | Minecraft ships unobfuscated (Fabric targets use the non-remapping Loom plugin) and requires Java 25; day time comes from the world clock. |
| 26.2 | Entity type constants moved from `EntityType` to `EntityTypes`. |

### Testing

```bash
./gradlew build gameTests smokeTests -Ptargets=1.21.1,26.3
```

- **Unit tests** (run by `build` on every Fabric target) cover personality distribution and traits, configuration validation, opt-in defaults, bounded memories and relationships, familiarity decay, gift cooldowns, distrust expiry, and saved data, including loading older saves.
- **Game tests** (`gameTests`, every target on Fabric and NeoForge) run real servers to check the mixins, saving and loading, events, interaction limits, behavior cancellation, and social behaviors such as baby imitation, friendship and mentorship. The test bodies live once in `common/src/gametest`; `fabric/src/gametest` and `neoforge/src/gametest` register them with each loader's API. Each test runs alone in its own batch, because villagers hear each other's events from 64 blocks away, and its villagers make this mod's decisions only when the test asks for one.
- **Smoke tests** (`smokeTests`) boot each Fabric server far enough to initialize its settings, and start a real Forge server that must load the mod, except on 26.2, whose Forge 65.1.7 crashes on any dedicated server. Forge has no game tests here.
- CI runs all of them on every Minecraft version, five versions at a time, for every pull request and every push to `main`. A job that fails on a download runs once more after a minute. For `v*` tags it publishes the jars on GitHub Releases and uploads them to CurseForge.

Neither test server accepts the Minecraft EULA. How behaviors look and how often they happen in a real village still need playtesting in the game.

### Adding a Minecraft version

1. Create `versions/<minecraft>/version.properties` by copying the nearest version, then set its `loaders` line and each loader's version and range.
2. Run `./gradlew build gameTests smokeTests -Ptargets=<minecraft>`.
3. Fix whatever fails with a directive, preferably in one of the compat classes.
4. Check the mixin targets against that version's Minecraft classes. The client-only model mixin is not exercised by the server tests.
5. Add the version to the Download table above and to `MATRIX` in `.github/scripts/test_curseforge_upload.py`.

### Adding a behavior

1. Add a switch to [Feature.java](common/src/main/java/com/buildwithoutreason/villagersalive/config/Feature.java). Pass `false` to the constructor to make it opt-in. Existing config files gain it automatically.
2. If personalities should differ, add a trait to [Personality.java](common/src/main/java/com/buildwithoutreason/villagersalive/data/Personality.java) and list it on the relevant personalities.
3. Add the logic to the matching stage in `behavior/`. [BehaviorEngine](common/src/main/java/com/buildwithoutreason/villagersalive/behavior/BehaviorEngine.java) runs fear first, then events, players, world, social and ambient; the first stage that starts something ends the decision. Start every action through `Actions.start` or `Actions.watch`, which enforce cooldowns, interaction limits and vanilla priority.
4. If the behavior saves data, extend `VillagerState.write`/`read`, raise `DATA_VERSION` and add a migration unit test.
5. Add a game test to `VillageTests.ALL` and register it in both adapters, in a batch of its own. On Fabric that also takes an empty test environment in `fabric/src/gametest/resources/data/villagersalive_tests/test_environment/`. Then update this README and the example configuration.

The build uses Mojang's mappings with [Fabric Loom](https://docs.fabricmc.net/develop/loom/), [ForgeGradle](https://github.com/MinecraftForge/ForgeGradle) and [NeoForge ModDevGradle](https://github.com/neoforged/ModDevGradle), whose legacy plugin also builds Forge 1.20.1. No Architectury runtime, networking framework or configuration library is needed.

## Contributing

Bug reports, ideas and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before you start, and report security problems as described in [SECURITY.md](SECURITY.md).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## AI disclosure

The mod is developed with the help of AI tools. Every screenshot on this page was taken in the game.

The project icon is arranged from Minecraft's own villager and particle textures, which belong to Mojang Studios.

## License

[MIT](LICENSE) © 2026 BuildWithoutReason
