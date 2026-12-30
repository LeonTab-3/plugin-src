# Juggernaut

One player is very strong. Who beats the juggernaut becomes the next one.

**[Download Juggernaut.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Juggernaut-v1.0/Juggernaut.jar)** · Category: Minigames & Events

## How it works

Everybody joins with /juggernaut and needs an empty inventory. The team starts the round with /juggernaut start. Without own places from /juggernaut addspawn it begins where the starting player stands.

## Installation

1. Put `Juggernaut.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/juggernaut` | Joins or leaves the next round, or manages the game | `/juggernaut, or /juggernaut <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `juggernaut.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Juggernaut/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Points for every kill as the juggernaut and for beating the juggernaut
points-to-win: 10
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
