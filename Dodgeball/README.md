# Dodgeball

Three lives, many snowballs. Who is hit too often is out.

**[Download Dodgeball.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Dodgeball-v1.0/Dodgeball.jar)** · Category: Minigames & Events

## How it works

Everybody gets a new snowball every second. The last player with a life wins. Everybody joins with /dodgeball and needs an empty inventory. The team starts the round with /dodgeball start. Without own places from /dodgeball addspawn it begins where the starting player stands.

## Installation

1. Put `Dodgeball.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/dodgeball` | Joins or leaves the next round, or manages the game | `/dodgeball, or /dodgeball <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `dodgeball.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Dodgeball/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
lives: 3
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
