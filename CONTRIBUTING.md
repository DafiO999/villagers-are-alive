# Contributing to Villagers Are Alive!

Thanks for helping. Bug reports, fixes, new behaviors and new Minecraft versions are all welcome.

These rules apply to everyone who works on the mod, its core developers included. [Rules for core developers](#rules-for-core-developers) adds the few extra rules that only make sense for the people who run the project.

- **Core developers:** the maintainer, Daniil ([DafiO999](https://github.com/DafiO999)), and the AI coding agents working in the maintainer's sessions.
- **Contributors:** everyone else.

## Before you start

- **Bugs:** search the [issues](https://github.com/DafiO999/villagers-are-alive/issues) first, then open a bug report with the template.
- **Small changes** such as typo fixes and clear bug fixes can go straight to a pull request.
- **New behaviors and large changes:** open an issue first and wait for a core developer to agree on the approach. A large pull request that nobody discussed may be closed, however good the code is.
- **Security problems:** don't open a public issue. See [SECURITY.md](SECURITY.md).

Everyone taking part follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## Ground rules

### Villages stay vanilla at heart

Players add the mod to worlds they have played for months, and remove it again. It has to fit into vanilla villages without taking them over.

- Vanilla always wins. Work, sleep, panic, raids, hiding, trading, breeding and any walk target vanilla sets come first. The mod never replaces the villager Brain or writes its walk-target memories.
- Personalities never change professions, trades, prices, gossip or vanilla reputation.
- Behaviors are brief and occasional. A reaction depends on personality, familiarity, chance and cooldowns; a nearby player never guarantees one. No behavior may run in a loop, spam particles or sounds, or follow a player for long.
- The server makes every decision. The mod adds no network protocol, registries, blocks, items or world generation, so players without it can join a server that has it.
- Players see the mod only through villagers: movement, head turns, vanilla particles and sounds. No chat messages, labels or other text in the game.

### Saves stay compatible

- Villagers saved by any earlier release load unchanged. Saved data stays under the `VillagersAlive` key, so removing the mod leaves ordinary vanilla villagers.
- If a change alters what is saved, raise `DATA_VERSION` in `VillagerState` and add a unit test that loads the old format.
- Never rename or remove a key in `config/villagersalive.json` or a `behaviors` switch. Existing config files keep loading, and a new switch gets its default automatically.

### Every Minecraft target builds

- `common/src/` is shared by every Minecraft version and loader. Code that differs between versions goes in `//#if` blocks, kept mostly in `compat/Compat.java`, `compat/Nbt.java` and `TestCompat.java`. Write the 1.21.1 branch as plain code so editors understand the file.
- One jar per Minecraft version and loader: no jar covers several Minecraft versions or loaders. The targets match Better World Generation's: each `versions/<minecraft>/version.properties` lists its loaders. Don't release a target without building and testing it.

### Code

- Follow the style of the code around you: 4-space indentation, clear names, small focused classes.
- Comments explain why, not what. Document any public method or constant whose meaning isn't obvious from its name.
- Behaviors check personality traits, never personality names. Start every action through `Actions.start` or `Actions.watch`, which enforce cooldowns, interaction limits and vanilla priority.
- The mod requires only its mod loader: no Fabric API, no libraries. Discuss any new dependency in an issue first.
- The mod runs on clients and dedicated servers. Keep client-only code, such as the model mixin, out of code that runs on the server.
- Villager code runs for every loaded villager. Keep idle ticks to a few checks, reuse the one entity query each observation makes, and never scan the whole world, load chunks or search blocks.

### Writing for players

- Write the README, changelog and release notes in plain language for players. Technical details belong under Building from source.
- Changelog entries and release notes describe what changes in the game, not how the code changed.

### Images

- Images belong in the repository, in the folder for their use: README screenshots in `images/screenshots/` and CurseForge artwork in `images/curseforge/`.
- Every screenshot is taken in the game. Setting up a scene with commands is fine, and so are cropping and resizing; generated, painted-over or composited images are not.
- Save screenshots as JPEG and keep each one to a few hundred KB.

### What goes in the repository

Commit only source and the files other developers need: code, resources, build files, CI, tests, scripts, images, `README.md`, `CHANGELOG.md` and `LICENSE`.

Keep these out: IDE settings, `run/` folders, logs, worlds, built jars, videos, personal notes and local documentation. Never commit passwords, tokens or other secrets.

### AI tools

The mod is developed with the help of AI tools, and you may use them too.

- You are the author of what you submit. Read, understand and test every line before you open a pull request, and be ready to explain any of it in review.
- AI-assisted changes meet the same standard as any other change: the same tests, the same review.
- Commit under your own name. Don't add AI tools as co-authors and don't add "Generated with" lines to commits or pull requests.
- Don't use AI-generated screenshots. See [Images](#images).

## Branches

- `main` is always releasable: it builds, its tests pass and its jars work. Nobody pushes to `main` directly; every change arrives through a pull request.
- Start each change on its own branch from the latest `main`. Contributors branch in their fork, core developers in this repository.
- Name branches in short kebab-case that says what they change, for example `fix-baby-follow-timeout`, `jukebox-dancing` or `port-26-4`.
- To update a branch, rebase it onto `main` instead of merging `main` into it.
- Delete the branch once it is merged.

## Commits

- Write the subject in the imperative mood, start it with a capital letter, leave out the final period and keep it under about 72 characters. Say what changes, ideally for the player:
  - `Let friends visit the spot where a villager died`
  - `Stop babies following players into boats`
- Add a body when the reason isn't obvious. Explain why, wrapped at 72 characters.
- Make one logical change per commit. Every commit builds and passes the tests.
- Don't mix reformatting or unrelated cleanup into a change.
- Release commits are titled `Release X.Y.Z: <short summary>` and are made only by core developers.

## Pull requests

- **Title:** written like a commit subject. It becomes the commit message when the pull request is squashed.
- **Description:**
  - what changes for players, and why
  - how you tested it: Minecraft versions, loaders, config changes, and what you saw in the game
  - screenshots taken in the game for anything visible
  - the issue it closes, for example `Fixes #12`
- Keep each pull request to one topic. Open it as a draft if you want early feedback.
- Update `README.md` in the same pull request when your change adds or changes something it describes, such as a behavior, a setting, a supported version or compatibility with another mod. New screenshots follow the [Images](#images) rules.
- Update `config/villagersalive.example.json` with any new setting.
- Don't change `mod_version` or add a release section to `CHANGELOG.md`; core developers do both when releasing. The player-facing summary in your description is what goes into the changelog.
- CI must pass: the build, unit tests, game tests and smoke tests on every Minecraft version and loader.
- Answer review comments by pushing new commits. Don't force-push while a review is in progress unless a reviewer asks you to rebase.
- Pull requests are squash-merged, which keeps the history of `main` linear.

## Testing

Run these before you open a pull request. `-Ptargets` limits the run to the oldest and newest Minecraft versions, which is much faster than all of them:

```bash
./gradlew build gameTests smokeTests -Ptargets=1.21.1,26.3
```

CI runs the same on every Minecraft version. For code inside `//#if` blocks, also test the versions on both sides of each condition. Add unit tests for new logic in `data/` and `config/`, and a game test for each new behavior in `VillageTests.ALL`, registered for Fabric and NeoForge in a batch of its own (see the README's [Adding a behavior](README.md#adding-a-behavior)).

For anything players see, watch it in the game:

```bash
./gradlew :fabric:26.3:runClient -Ptargets=26.3 -Ploaders=fabric
```

Check that the behavior shows up in ordinary play, stays brief, and gives way to vanilla when a villager needs to work, sleep or flee.

## Versions

Versions follow `MAJOR.MINOR.PATCH`:

- **PATCH:** fixes that change no saved data and no setting.
- **MINOR:** new behaviors, settings and Minecraft versions. Old saves and config files keep loading.
- **MAJOR:** a change that breaks existing saves or config files. Avoid it.

## Rules for core developers

Core developers follow every rule above, including pull requests and CI for their own changes. In addition:

- **The maintainer decides** which contributions are accepted. Merging pull requests, creating tags and releases, uploading to CurseForge and changing repository settings are the maintainer's actions: the maintainer does them, or an AI agent does them at the maintainer's request. The maintainer may merge their own pull requests without a second review once CI passes.
- **Review:** every contributor pull request is reviewed by a core developer before it is merged. Reviews are about the change, not the person, and explain what needs to change and why.
- **Releases:**
  1. Open a release pull request that sets `mod_version` in `gradle.properties`, adds the new version at the top of `CHANGELOG.md` and updates the README where needed. Title it `Release X.Y.Z: <short summary>`.
  2. After CI passes, squash-merge it.
  3. When the maintainer declares the version complete, tag the merge commit `vX.Y.Z`. CI builds a jar for every Minecraft version and loader, publishes them on GitHub Releases and uploads them to CurseForge, each with this version's changelog section. It checks the tag, the changelog and the CurseForge tags before publishing anything, and waits for the maintainer's approval.
- **Local material:** release upload notes, the CurseForge description and other working notes stay in the ignored `docs/` folder and are never committed.

### AI agents

AI agents are core developers and follow all of the above. Because they act on the maintainer's behalf, they also:

- commit, push and open pull requests only when the maintainer asks
- merge pull requests, upload files or change repository settings only when the maintainer asks for that action
- publish a version on GitHub Releases and CurseForge once the maintainer says it is complete and released. If a version looks finished and the maintainer hasn't said so, they ask whether to publish it and never publish on their own
- never force-push to `main` or rewrite published history
- commit with the maintainer's own git identity, with no co-author trailers or other AI attribution
- launch Minecraft only on a private display with silent audio, as described in [AGENTS.md](AGENTS.md)

## License

By contributing, you agree that your contribution is released under the [MIT License](LICENSE), and you confirm that you have the right to submit it. Don't copy code or assets from Minecraft or from other mods unless their license allows it and the source is credited.
