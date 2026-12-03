# Cozy Crafters private CitizensCMD fork

Private maintenance fork for **Paper 26.2 and 26.3 / Java 25**, using one
**2.7.3-cozy.6** JAR. Keeps the `CitizensCMD` plugin name, `/npcmd`, permissions,
NPC IDs, and existing data paths. Built against Citizens API 2.0.43-SNAPSHOT;
the server must also run a Citizens build that supports its Minecraft version.
This updates the CitizensCMD addon, not the separate Citizens NPC plugin.

## Build

```sh
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home mvn clean verify
```

On other systems, set `JAVA_HOME` to the installed Java 25 JDK.
Install `target/CitizensCMD-2.7.3-cozy.6.jar`, not the `original-` JAR.
Maven resolves dependencies from their public repositories; Citizens and Triumph
remain snapshot dependencies inherited from the upstream build setup.

## Dual-version verification

Compile against Paper 26.2 build 117, then run the same compiled classes with
Paper 26.3 build 40 alpha (without recompiling):

```sh
mvn clean verify
mvn surefire:test -Dpaper.version=26.3.build.40-alpha
```

The existing sound fixes, NPC IDs, commands, permissions, cooldowns and
one-time actions retain their existing formats. No configuration migration or
server data reset is needed. Upstream update checks remain disabled.

## Upgrade from an earlier version

1. Stop the server and back up `plugins/CitizensCMD/` and `plugins/Citizens/`.
   Run `/npcmd reload` before stopping the old plugin to flush recent cooldowns.
2. Replace the old CitizensCMD JAR with the new JAR; leave only one copy installed.
3. Keep the complete CitizensCMD data folder, including `config.yml`, `lang/`,
   `data/saves.yml`, and `data/cooldowns.yml`. No data migration is required.
4. Start with Paper 26.2 or 26.3, Java 25, and a matching Citizens build.
5. Check `/npcmd`, left/right clicks, console/player/permission commands,
   delayed commands, messages, sounds, prices, and cooldowns using a test NPC.
   Confirm one-time actions remain consumed after restart.

Vault and PlaceholderAPI remain optional. Test prices with the server's actual
Vault economy provider and placeholders with its installed expansions. A staging
server should also test with both optional plugins absent and a PlugManX reload.

## Copying all NPCs to another world

For a seasonal spawn built with the same layout, copy every NPC across in one go:

```text
/npcmd copyworld world christmas_spawn          (shows what it would copy)
/npcmd copyworld world christmas_spawn confirm  (copies them)
```

Each copy lands at the same x/y/z in the target world with the same skin, settings and click
commands; the originals stay. Running it again only copies NPCs that don't have a copy there yet.
Copies get new NPC ids, so other plugins that point at an NPC id still point at the original.
Remove copies afterwards with Citizens' own `/npc remove`. Copies keep the original's name; see the
next section if their nametags misbehave.

## Fixing player NPCs that share a name

Player NPCs hide their nametag through a scoreboard entry keyed by their name, so two player NPCs with
the same name (for example after `/npc copy` or `copyworld`) fight over it: the nametag shows when it
shouldn't and `/npc name` seems to do nothing. To give every player NPC a unique name:

```text
/npcmd fixnames          (lists the renames)
/npcmd fixnames confirm  (renames them)
```

The oldest NPC with each name keeps it; the others get a number, e.g. `Santa 2`, trimmed to fit 16
characters. Names that differ only in case, colour codes or after the 16th character count as the same.
Afterwards, run `/npc name` on any renamed NPC whose nametag should still be hidden.

## NPC sounds

With an NPC selected, add a sound using `sound [volume] [pitch]`:

```text
/npcmd add sound ENTITY_VILLAGER_YES 1 1
/npcmd add sound minecraft:entity.villager.yes 0.7 1.4
```

Volume and pitch both default to 1 when omitted. Existing Bukkit names remain
supported, along with Minecraft resource keys and resource-pack sound keys.
Client resource-pack sounds require that sound to exist in the player's pack.
Malformed entries now log a warning identifying the NPC. Version 2.7.3-cozy.3
fixes the uppercase-name playback failure, dotted/namespaced parsing, and the
old bug that wrote pitch into volume. Existing saved entries need no migration.

## PlugManX reloads

Version 2.7.3-cozy.2 adds explicit command-map and listener cleanup, removes
all temporary permission attachments (including when commands throw), closes the
cooldown saver before unload, and keeps confirmation timers on the server thread.
Cleanup continues if an individual step fails; errors are logged.

For replacing an already installed JAR:

1. Run `/plugman unload CitizensCMD` and confirm it unloaded.
2. Replace the JAR, keeping only one CitizensCMD JAR in `plugins/`.
3. Run `/plugman load CitizensCMD`.

For testing the installed version, run `/plugman reload CitizensCMD`, then check
`/npcmd` help/tab completion and NPC clicks. Repeat once and confirm each click
runs once and cooldowns/one-time actions remain intact. Reload CitizensCMD while
Citizens, Vault and the economy provider remain loaded. Pending delayed commands
and unconfirmed payments are cancelled at unload; they are not replayed.

These lifecycle behaviors have automated coverage; an actual PlugManX/Paper
reload still needs to be checked on the server. No server was modified here.
Command reference: https://github.com/Test-Account666/PlugManX

## Maintenance

- Server fork: [Cheddah01/CitizensCMD-CozyFork](https://github.com/Cheddah01/CitizensCMD-CozyFork), branch `master`.
- Local branch: `cozy/26.2`, tracking `origin/master`; `upstream` remains HexedHero/CitizensCMD.
- Upstream update checks are disabled, including when an existing config retains
  `check-updates: true`, so this fork does not recommend replacing itself with 2.7.2.
- Messaging now uses Paper's native Adventure API. The documented
  `CitizensCMD.getApi()` remains; the old internal `getAudiences()` bridge is removed.
- Shutdown flushes cooldowns, cancels tasks, unregisters commands/channels,
  shuts down metrics, and clears static API/economy references.
- Fourteen automated tests cover data preservation, invalid-file protection, late saves,
  command removal, temporary permissions, cleanup failures, config, and chat parsing.
- Build and automated tests pass. Actual NPC clicks, optional integrations, and
  PlugManX reload have **not** been tested on a running server.

See [CHANGELOG.md](CHANGELOG.md) and [NOTICE.md](NOTICE.md).

---

## Upstream project information

![CitizensCMD Logo](https://i.imgur.com/Tlweggt.png)
[![Spigot Project](https://img.shields.io/badge/Spigot-CitizensCMD-blue.svg?longCache=true&style=flat-square)](https://www.spigotmc.org/resources/30224/)
[![GitHub issues](https://img.shields.io/github/issues/HexedHero/CitizensCMD.svg?longCache=true&style=flat-square)](https://github.com/HexedHero/CitizensCMD/issues)
![GitHub issues](https://img.shields.io/github/last-commit/HexedHero/CitizensCMD.svg?longCache=true&style=flat-square)
[![GitHub issues](https://img.shields.io/badge/Guide-Wiki-blue.svg?longCache=true&style=flat-square)](https://github.com/HexedHero/CitizensCMD/wiki)
![GitHub](https://img.shields.io/github/license/HexedHero/CitizensCMD.svg?style=flat-square)

# CitizensCMD
**CitizensCMD** is an addition to the plugin [Citizens](https://www.spigotmc.org/resources/13811/) that allows you to execute commands by clicking an NPC.
This plugin **NEEDS** Citizens to be installed, get it [here](https://www.spigotmc.org/resources/13811/).

## Guide
Need help? Check out the [wiki](https://github.com/HexedHero/CitizensCMD/wiki) for more informations!

## Useful links

  + [Project page](https://www.spigotmc.org/resources/30224/)
  + [Citizens page](https://www.spigotmc.org/resources/13811/)
  + [Wiki](https://github.com/HexedHero/CitizensCMD/wiki)
  + [Issues](https://github.com/HexedHero/CitizensCMD/issues)

## Author

+ **HexedHero** (Maintainer)
+ **Mateus Moreira** - LichtHund - [@LichtHund](https://twitter.com/LichtHund) (Creator)

*A special thanks to **Glare** - [darbyjack](https://github.com/darbyjack); For helping me build this.*
