# EggHunt

Hides eggs all around. Who finds the most of them wins.

**[Download EggHunt.jar](https://github.com/LeonTab-3/plugin-src/releases/download/EggHunt-v1.0/EggHunt.jar)** · Category: Minigames & Events

## Installation

1. Put `EggHunt.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/egghunt` | Hides eggs around you, or ends the hunt | `/egghunt start [eggs] or /egghunt stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `egghunt.manage` | Start and stop an egg hunt | op |

## Configuration

After the first start the settings are in `plugins/EggHunt/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How far away from the start the eggs can be
radius: 40
# How many eggs /egghunt start hides
eggs: 10
seconds: 300
# The winner gets this
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
