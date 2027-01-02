# SupplyDrop

Drops a chest full of loot somewhere in the world.

**[Download SupplyDrop.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SupplyDrop-v1.0/SupplyDrop.jar)** · Category: World & Survival

## How it works

Every 30 minutes a chest with loot lands somewhere, as long as at least two players are online. The chat says where. Who is there first gets everything. After 15 minutes it disappears. `/supplydrop` starts one at once.

## Installation

1. Put `SupplyDrop.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/supplydrop` | Starts a supply drop right now | `/supplydrop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `supplydrop.start` | Start a supply drop by command | op |

## Configuration

After the first start the settings are in `plugins/SupplyDrop/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes between two supply drops
interval-minutes: 30
# Nothing drops while fewer players are online
min-players: 2
# Minutes until a chest that nobody found disappears
despawn-minutes: 15
# The chest lands in this world, at most this many blocks away from the spawn
world: world
radius: 1000
# Every line is: item, smallest amount, largest amount, chance in percent
loot:
  - DIAMOND 2 6 80
  - GOLDEN_APPLE 1 4 70
  - ENDER_PEARL 2 8 60
  - EXPERIENCE_BOTTLE 8 24 60
  - IRON_INGOT 10 32 90
  - TNT 4 12 40
  - OBSIDIAN 4 16 40
  - NETHERITE_SCRAP 1 2 20
  - TOTEM_OF_UNDYING 1 1 10
  - ENCHANTED_GOLDEN_APPLE 1 1 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
