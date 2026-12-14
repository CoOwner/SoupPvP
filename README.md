# SoupPvP

> Preserving the golden era of Minecraft Soup PvP.

![Java](https://img.shields.io/badge/Java-8-orange?style=flat-square)
![Minecraft](https://img.shields.io/badge/Minecraft-1.7.10-559B35?style=flat-square)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square)
![Status](https://img.shields.io/badge/Status-Legacy-lightgrey?style=flat-square)

## Overview

SoupPvP, internally known as **Brawl**, is MineRIP's legacy KitPvP project developed during 2020–2021.

The project brings together multiple generations of competitive Soup PvP, combining the original MineHQ KitPvP experience with the classic SkylandKits gameplay of 2014–2017, particularly its July 2017 iteration.

It incorporates later-generation features from Lunar Soup while drawing heavily from EliteKits for its distinctive gameplay mechanics, competitive systems, and in-game messaging.

The objective was simple: bring the best aspects of the Soup PvP community together into a single experience without losing what made the original gamemode special.

## Inspirations

| Server | Influence |
|---|---|
| **MineHQ KitPvP** | Original old-school competitive KitPvP experience. |
| **SkylandKits** | Classic gameplay and mechanics, particularly its July 2017 iteration. |
| **Lunar Soup** | Later-generation features and quality-of-life improvements. |
| **EliteKits** | Signature gameplay mechanics, competitive features, and in-game messaging. |

## Features

### Combat & Kits

- Classic free-for-all Soup PvP.
- Instant soup healing.
- Soup refill signs.
- Custom kits with unique abilities.
- Default and specialized kits.
- Interactive kit selection.
- Kit randomization.
- Individual kit statistics.
- Configurable kit availability.
- Custom death messages.

### Practice & Matchmaking

- Ranked and unranked queues.
- Elo-based matchmaking.
- Quick Match system.
- Direct duel requests.
- Custom duel loadouts.
- Multiple predefined loadouts.
- Rematch system.
- Post-match inventory inspection.
- Dedicated duel arenas.
- Match restrictions and spectator functionality.

### Progression & Economy

- Player profiles and persistent statistics.
- Killstreak tracking and rewards.
- Player bounties.
- Coin-based economy.
- Achievements.
- Individual and global leaderboards.
- NPC leaderboards.
- Event rewards.

### Server Systems

- King of the Hill (KOTH).
- Custom regions and arenas.
- Configurable warps.
- Spawn protection.
- Spectator mode.
- Dynamic scoreboards.
- Custom nametags.
- Player settings.
- MongoDB persistence.
- Flat-file JSON storage.

## Events & Minigames

The project features an integrated event system with event hosting, player registration, team management, countdowns, spectators, and rewards.

The following minigames have active implementations in the source:

| Event | Format |
|---|---|
| **Sumo** | Individual competitive event. |
| **Team Sumo** | Team-based Sumo. |
| **One in the Chamber** | Individual elimination-based event. |
| **One Man Army** | Free-for-all combat event. |
| **Elimination** | Individual elimination tournament. |
| **Team Elimination** | Team-based elimination tournament. |

Events require their respective maps and server configuration.

Additional experimental and retired minigames are preserved within the source code but are not part of the active event lineup.

## Technical Stack

| Component | Technology |
|---|---|
| Language | Java 8 |
| Server Platform | Spigot 1.7.10 |
| Build System | Maven |
| Database | MongoDB |
| Artifact | Brawl |
| Main Class | `net.orbitgames.brawl.Brawl` |

### Dependencies

- Spartan
- Pivot
- ProtocolLib
- StaffUtils
- WorldEdit
- Fanciful
- Lombok
- Spigot

## Building

Clone the repository and build using Maven:

```bash
git clone https://github.com/CoOwner/SoupPvP.git
cd SoupPvP
mvn clean install
```

This project relies on legacy dependencies and its original server environment. Compatibility with modern Minecraft versions, Java versions, and dependency repositories is not guaranteed.

## Project Status

This repository is preserved for historical, educational, and reference purposes.

Active development, maintenance, and official support are no longer planned.

Developers interested in classic Minecraft PvP are welcome to explore the implementation, learn from its architecture, and carry its ideas forward, subject to the applicable licensing terms.

## Credits

A special shout-out to **MANNY** for the original codebase and for allowing it to be forked and built upon.

- MineRIP
- MineHQ
- SkylandKits
- Lunar Soup
- EliteKits
- The original Soup PvP community.

## License

The intention is to make this project freely available for personal, educational, and commercial use, including modification, redistribution, and derivative projects.

Refer to the repository's LICENSE file once published. Third-party components remain subject to their respective licenses.

---

*For those who remember when a bowl of mushroom stew was all you needed.*
