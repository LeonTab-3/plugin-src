# AcidRain

Rain hurts everybody who has no roof and no helmet.

**[Download AcidRain.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AcidRain-v1.0/AcidRain.jar)** · Category: World & Survival

## How it works

The challenge is off at first. Turn it on with `enabled: true` in the config.yml and name the worlds. During rain, everybody without a roof gets hurt again and again. A helmet protects you, but the rain wears it down until it breaks.

## Installation

1. Put `AcidRain.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `acidrain.immune` | Rain never hurts | false |

## Configuration

After the first start the settings are in `plugins/AcidRain/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Turn it on when you want this challenge
enabled: false
damage: 1.0
# Seconds between two hits
every-seconds: 3
# A helmet protects, but gets damaged by the rain
helmet-protects: true
worlds: [world]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
