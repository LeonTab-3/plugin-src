# WoolGather

Shear as many sheep as you can. Rare colors count more.

**[Download WoolGather.jar](https://github.com/LeonTab-3/plugin-src/releases/download/WoolGather-v1.0/WoolGather.jar)** · Category: Minigames & Events

## How it works

Everybody joins with /woolgather and needs an empty inventory. The team starts the round with /woolgather start. Without own places from /woolgather addspawn it begins where the starting player stands.

## Installation

1. Put `WoolGather.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/woolgather` | Joins or leaves the next round, or manages the game | `/woolgather, or /woolgather <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `woolgather.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/WoolGather/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
sheep: 20
radius: 14
# The longest time of a round
seconds: 120
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
