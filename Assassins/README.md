# Assassins

Everybody has one secret target. Kill it and get the next one.

**[Download Assassins.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Assassins-v1.0/Assassins.jar)** · Category: Minigames & Events

## How it works

The compass points to your target. Killing somebody else costs a point, unless this player hunts you. Everybody joins with /assassins and needs an empty inventory. The team starts the round with /assassins start. Without own places from /assassins addspawn it begins where the starting player stands.

## Installation

1. Put `Assassins.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/assassins` | Joins or leaves the next round, or manages the game | `/assassins, or /assassins <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `assassins.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Assassins/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
kills-to-win: 8
# The longest time of a round
seconds: 600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
