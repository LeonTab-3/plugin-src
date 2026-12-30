# BoatRace

Race over a track of ice in a boat and steer around the blocks.

**[Download BoatRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BoatRace-v1.0/BoatRace.jar)** · Category: Minigames & Events

## How it works

All boats start next to each other. The blocks on the ice are at other places every time. Whoever leaves the boat is put back into it. Everybody joins with /boatrace and needs an empty inventory. The team starts the round with /boatrace start. Without own places from /boatrace addspawn it begins where the starting player stands.

## Installation

1. Put `BoatRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/boatrace` | Joins or leaves the next round, or manages the game | `/boatrace, or /boatrace <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `boatrace.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/BoatRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
length: 120
# The longest time of a round
seconds: 240
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
