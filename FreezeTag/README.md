# FreezeTag

The catchers freeze everybody they touch, and free players thaw their friends.

**[Download FreezeTag.jar](https://github.com/LeonTab-3/plugin-src/releases/download/FreezeTag-v1.0/FreezeTag.jar)** · Category: Minigames & Events

## How it works

One of four players is a catcher with a red helmet. Hit somebody to freeze or free them. The catchers win when nobody can move anymore. Everybody joins with /freezetag and needs an empty inventory. The team starts the round with /freezetag start. Without own places from /freezetag addspawn it begins where the starting player stands.

## Installation

1. Put `FreezeTag.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/freezetag` | Joins or leaves the next round, or manages the game | `/freezetag, or /freezetag <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `freezetag.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/FreezeTag/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The longest time of a round
seconds: 180
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
