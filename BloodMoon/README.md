# BloodMoon

Some nights are far more dangerous, but also more rewarding.

**[Download BloodMoon.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BloodMoon-v1.0/BloodMoon.jar)** · Category: World & Survival

## How it works

About every seventh night the moon turns red. Monsters have more health and hit harder, but they drop twice as much. Nobody can sleep in such a night. `/bloodmoon start` begins one at once.

## Installation

1. Put `BloodMoon.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/bloodmoon` | Starts or stops a blood moon | `/bloodmoon <start\|stop>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `bloodmoon.control` | Start and stop a blood moon by command | op |

## Configuration

After the first start the settings are in `plugins/BloodMoon/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Chance in percent that a night becomes a blood moon
chance: 15
# Monsters that spawn during a blood moon are this many times stronger
health-multiplier: 2.0
damage-multiplier: 1.5
# Their items and experience are multiplied by this
drop-multiplier: 2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
