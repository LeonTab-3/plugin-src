# BedRush

Two islands and two beds. Destroy the bed of the others, then defeat them.

**[Download BedRush.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BedRush-v1.0/BedRush.jar)** · Category: Minigames & Events

## How it works

As long as your bed is there, you come back after a death. Later you are out. Everybody gets wool, a sword, a pickaxe and shears. Wool comes back every few seconds. Everybody joins with /bedrush and needs an empty inventory. The team starts the round with /bedrush start. Without own places from /bedrush addspawn it begins where the starting player stands.

## Installation

1. Put `BedRush.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bedrush` | Joins or leaves the next round, or manages the game | `/bedrush, or /bedrush <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `bedrush.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/BedRush/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The longest time of a round
seconds: 900
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
