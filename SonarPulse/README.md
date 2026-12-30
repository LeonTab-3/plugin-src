# SonarPulse

A device that shows all mobs around you through the walls for some seconds.

**[Download SonarPulse.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SonarPulse-v1.0/SonarPulse.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from amethyst shards and a bell. Every pulse lets all mobs glow and tells you how many of each kind there are.

## Installation

1. Put `SonarPulse.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/sonar` | Gives you or another player a sonar device | `/sonar [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `sonarpulse.give` | Get a sonar device by command | op |

## Configuration

After the first start the settings are in `plugins/SonarPulse/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
radius: 40.0
seconds: 8
cooldown: 20
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
