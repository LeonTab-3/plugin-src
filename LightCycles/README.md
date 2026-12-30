# LightCycles

Everybody leaves a wall of light behind. Do not run into a wall, and never stand still.

**[Download LightCycles.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LightCycles-v1.0/LightCycles.jar)** · Category: Minigames & Events

## How it works

The walls are three blocks high, so nobody jumps over them. Who stands still for two seconds or is shut in without moving is out. Everybody joins with /lightcycles and needs an empty inventory. The team starts the round with /lightcycles start. Without own places from /lightcycles addspawn it begins where the starting player stands.

## Installation

1. Put `LightCycles.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lightcycles` | Joins or leaves the next round, or manages the game | `/lightcycles, or /lightcycles <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lightcycles.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/LightCycles/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
size: 41
# The longest time of a round
seconds: 240
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
