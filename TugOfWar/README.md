# TugOfWar

Two teams pull a rope. Sneak as fast as you can to pull harder.

**[Download TugOfWar.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TugOfWar-v1.0/TugOfWar.jar)** · Category: Minigames & Events

## How it works

Every time you begin to sneak, you pull a little. A team with fewer players pulls stronger, so it stays fair. Everybody joins with /tugofwar and needs an empty inventory. The team starts the round with /tugofwar start. Without own places from /tugofwar addspawn it begins where the starting player stands.

## Installation

1. Put `TugOfWar.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/tugofwar` | Joins or leaves the next round, or manages the game | `/tugofwar, or /tugofwar <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `tugofwar.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/TugOfWar/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How far the middle of the rope has to move
distance: 10
# The longest time of a round
seconds: 120
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
