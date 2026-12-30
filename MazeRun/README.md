# MazeRun

A new maze every round. Who finds the gold in the middle first?

**[Download MazeRun.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MazeRun-v1.0/MazeRun.jar)** · Category: Minigames & Events

## How it works

The maze is built in the air. Everybody begins in a corner, and all ways lead to the middle. Everybody joins with /mazerun and needs an empty inventory. The team starts the round with /mazerun start. Without own places from /mazerun addspawn it begins where the starting player stands.

## Installation

1. Put `MazeRun.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mazerun` | Joins or leaves the next round, or manages the game | `/mazerun, or /mazerun <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `mazerun.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/MazeRun/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Paths from one side to the other, an odd number
size: 15
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
