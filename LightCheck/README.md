# LightCheck

Flames show where monsters can spawn, so you know where a torch is missing.

**[Download LightCheck.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LightCheck-v1.0/LightCheck.jar)** · Category: World & Survival

## How it works

Use `/lightcheck` and look for flames on the ground. Monsters can spawn there. Blue flames mean that it is only dangerous at night. Place torches until no flame is left.

## Installation

1. Put `LightCheck.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/lightcheck` | Turns the flames at dark places on or off | `/lightcheck` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `lightcheck.use` | Use /lightcheck | true |

## Configuration

After the first start the settings are in `plugins/LightCheck/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many blocks around you are checked, up to 16
radius: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
