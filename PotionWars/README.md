# PotionWars

Everybody gets random potions to throw. Heal yourself and hurt the others.

**[Download PotionWars.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PotionWars-v1.0/PotionWars.jar)** · Category: Minigames & Events

## How it works

Good and bad potions come by chance. The last one who stands wins. Everybody joins with /potionwars and needs an empty inventory. The team starts the round with /potionwars start. Without own places from /potionwars addspawn it begins where the starting player stands.

## Installation

1. Put `PotionWars.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/potionwars` | Joins or leaves the next round, or manages the game | `/potionwars, or /potionwars <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `potionwars.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/PotionWars/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds-per-potion: 3
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
