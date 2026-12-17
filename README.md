# DifficultyCraft

A NeoForge mod for **Minecraft 1.21.1** that makes hostile mobs **stronger every in-game day**.
The longer your world survives, the more dangerous it gets: slowly at first, then brutally.

## What it does

- Every new day, newly spawned hostile mobs get more **health, damage, armor, armor toughness, speed,
  knockback resistance and detection range**.
- The ramp is **gradual and linear**: by default you reach the maximum after 100 days
  (day 51 = half the bonuses, day 101 = all of them).
- **Damage scaling covers every attack**: melee, skeleton arrows, creeper explosions, ghast fireballs, tridents.
- Every hostile mob counts, including the Wither. The **Ender Dragon always stays vanilla** so it stays beatable. Passive and neutral mobs stay vanilla too.
- Mob **spawning is untouched**: same amounts, places and times as vanilla. Only their strength changes.
- Mobs keep the stats of the day they spawned on.
- A blocky, Dungeons-inspired **HUD panel** shows the current day in a coloured block, the threat
  name, a 10-segment threat bar and the exact bonuses mobs spawn with right now.
- At dawn of each new day, a big **title announces the day** ("DAY 61 · THREAT RISES · RAVAGE II")
  and the day block flashes.

### Threat tiers

The six middle tiers climb through ranks I, II and III, so the name changes every 5–6 days.
Days below use the defaults (1 grace day, 100 days to max).

| Days | Tier |
|---|---|
| 1 (grace period) | Dawn |
| 2 – 17 | Wanderer I – III |
| 18 – 34 | Venture I – III |
| 35 – 50 | Peril I – III |
| 51 – 67 | Ravage I – III |
| 68 – 84 | Calamity I – III |
| 85 – 100 | Cataclysm I – III |
| 101+ | Apocalypse |

### Default bonuses at maximum difficulty

| Stat | Max bonus |
|---|---|
| Health | +300% (a zombie has 80 HP) |
| Damage to players | +200% |
| Armor | +10 points |
| Armor toughness | +4 |
| Movement speed | +30% |
| Knockback resistance | +0.5 |
| Follow range | +100% |

## Configuration

Everything can be changed in-game: **Mods → DifficultyCraft → Config**.

- **Difficulty** (`config/difficultycraft-server.toml`, used by every world on that game or server):
  `graceDays`, `daysToMax`, `scaleBosses`, `excludedMobs`, `announceNewDay`, and every max bonus above.
  `excludedMobs` lists mobs that always stay vanilla. It holds the Ender Dragon by default, so the
  final fight stays beatable however many days have passed.
- **HUD** (`config/difficultycraft-client.toml`): show/hide, corner, offsets, show stat details.

The day counter follows the world clock, so sleeping through the night counts as a day passing.

## Installing

1. Install [NeoForge](https://neoforged.net/) for Minecraft 1.21.1 (21.1.x).
2. Put `difficultycraft-<version>.jar` in your `mods` folder.

For multiplayer, install it on the server. Players who also install it get the HUD. Players without it can still join.

## Building

Requires Java 21.

```bash
./gradlew build
```

The jar ends up in `build/libs/`. Every push to GitHub also builds the jar automatically:
open the **Actions** tab, pick the latest run and download `difficultycraft-jar`.

To test in a dev client: `./gradlew runClient`.

## License

MIT
