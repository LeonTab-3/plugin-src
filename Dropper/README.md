# Dropper

Fall through a tall shaft without touching the bars. Water waits at the bottom.

**[Download Dropper.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Dropper-v1.0/Dropper.jar)** · Category: Minigames & Events

## How it works

Who touches something starts again at the top. Who finishes all levels first wins. Every level looks different. Everybody joins with /dropper and needs an empty inventory. The team starts the round with /dropper start. Without own places from /dropper addspawn it begins where the starting player stands.

## Installation

1. Put `Dropper.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/dropper` | Joins or leaves the next round, or manages the game | `/dropper, or /dropper <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `dropper.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Dropper/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Blocks to fall and blocks between two obstacles
height: 60
distance: 9
levels: 3
# The longest time of a round
seconds: 300
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
