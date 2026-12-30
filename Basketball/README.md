# Basketball

Throw balls at the basket. Hits from far away count more, and the basket moves.

**[Download Basketball.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Basketball-v1.0/Basketball.jar)** · Category: Minigames & Events

## How it works

The basket is a hopper on a board. A hit counts 1 point, from more than 10 blocks 2 points and from more than 16 blocks 3 points. Everybody joins with /basketball and needs an empty inventory. The team starts the round with /basketball start. Without own places from /basketball addspawn it begins where the starting player stands.

## Installation

1. Put `Basketball.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/basketball` | Joins or leaves the next round, or manages the game | `/basketball, or /basketball <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `basketball.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/Basketball/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
points-to-win: 30
# The basket goes to another place after this many seconds
move-seconds: 15
# The longest time of a round
seconds: 120
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
