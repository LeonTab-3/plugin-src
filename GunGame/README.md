# GunGame

Every kill gives you the next weapon. Who gets a kill with the last one wins.

**[Download GunGame.jar](https://github.com/LeonTab-3/plugin-src/releases/download/GunGame-v1.0/GunGame.jar)** · Category: Minigames & Events

## How it works

Use `/gungame addspawn` at some places. Players put their items away, join with `/gungame`, and `/gungame start` begins. Everybody has the same first weapon, and every kill gives the next one. Whoever gets a kill with the last weapon, a stick, wins.

## Installation

1. Put `GunGame.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/gungame` | Joins or leaves the next round, or manages the game | `/gungame, /gungame start, /gungame stop or /gungame addspawn` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `gungame.manage` | Set the spawns, start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/GunGame/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The first weapon to the last one
weapons:
  - NETHERITE_SWORD
  - DIAMOND_SWORD
  - IRON_SWORD
  - IRON_AXE
  - BOW
  - STONE_SWORD
  - GOLDEN_AXE
  - WOODEN_SWORD
  - STICK
# The winner gets this
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
