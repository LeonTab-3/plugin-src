# ElytraRace

Fly through rings with your elytra and beat the best times.

**[Download ElytraRace.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ElytraRace-v1.0/ElytraRace.jar)** · Category: Minigames & Events

## How it works

Fly to each place and use `/elytrarace addring` to build the way, ring by ring. Players fly through the first ring to begin and then through all others in order. Landing ends the race. `/elytrarace` shows the best times.

## Installation

1. Put `ElytraRace.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/elytrarace` | Shows the best times. Admins build the rings with it. | `/elytrarace or /elytrarace addring or /elytrarace removering` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `elytrarace.manage` | Add and remove rings | op |

## Configuration

After the first start the settings are in `plugins/ElytraRace/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How large the rings are. The number is the distance from the middle to the edge.
radius: 4
# For every new record of the whole server
reward: DIAMOND 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
