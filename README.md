# DifficultyCraft

A NeoForge mod for **Minecraft 1.21.1** that makes hostile mobs **stronger every in-game day**.
The longer your world survives, the more dangerous it gets: slowly at first, then brutally.

## What it does

- Every new day, newly spawned hostile mobs get more **health, damage, armor, armor toughness, speed,
  knockback resistance and detection range**.
- The ramp is **gradual and linear**: by default you reach the maximum after 100 days
  (day 51 = half the bonuses, day 101 = all of them).
- **Damage scaling covers every attack**: melee, skeleton arrows, creeper explosions, ghast fireballs, tridents.
- Mobs keep the stats of the day they spawned on. Passive mobs and (by default) bosses are left alone.
- A **HUD panel** shows the current day, a coloured threat bar (green → yellow → red → purple),
  the threat tier and the exact bonuses mobs spawn with right now.
- At dawn of each new day, a **title announces the day** and the threat level.

### Threat tiers

| Progress | Tier |
|---|---|
| 0% (grace period) | Calm |
| 1 – 19% | Uneasy |
| 20 – 39% | Dangerous |
| 40 – 59% | Brutal |
| 60 – 79% | Nightmare |
| 80 – 99% | Apocalyptic |
| 100% | Doom |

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

- **Difficulty** (per world, `saves/<world>/serverconfig/difficultycraft-server.toml`):
  `graceDays`, `daysToMax`, `scaleBosses`, `announceNewDay`, and every max bonus above.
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
