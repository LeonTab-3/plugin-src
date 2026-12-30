# MiniGolf

Hit the ball into the hole with as few strokes as possible, on a new course every time.

**[Download MiniGolf.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MiniGolf-v1.0/MiniGolf.jar)** · Category: Minigames & Events

## How it works

Look where the ball should go and left-click with the club. The longer you hold sneak before, the harder the stroke. The ball bounces off the walls. After ten strokes the next hole begins. Everybody joins with /minigolf and needs an empty inventory. The team starts the round with /minigolf start. Without own places from /minigolf addspawn it begins where the starting player stands.

## Installation

1. Put `MiniGolf.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/minigolf` | Joins or leaves the next round, or manages the game | `/minigolf, or /minigolf <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `minigolf.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/MiniGolf/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
holes: 3
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
