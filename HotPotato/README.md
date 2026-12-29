# HotPotato

Pass on the hot potato before it explodes.

**[Download HotPotato.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HotPotato-v1.0/HotPotato.jar)** · Category: Minigames & Events

## Installation

1. Put `HotPotato.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/hotpotato` | Joins or leaves the next round, or starts it | `/hotpotato, /hotpotato start or /hotpotato stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `hotpotato.manage` | Start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/HotPotato/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds until the potato explodes
fuse-seconds: 30
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
