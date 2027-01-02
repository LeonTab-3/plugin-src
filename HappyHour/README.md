# HappyHour

Double experience at certain times of the day.

**[Download HappyHour.jar](https://github.com/LeonTab-3/plugin-src/releases/download/HappyHour-v1.0/HappyHour.jar)** · Category: World & Survival

## How it works

Every day at 18:00, all experience counts twice for an hour. `/happyhour` shows when it is, and the team can start one at once with `/happyhour start`.

## Installation

1. Put `HappyHour.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/happyhour` | Shows when the next happy hour is, or starts one now | `/happyhour or /happyhour start` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `happyhour.start` | Start a happy hour by command | op |

## Configuration

After the first start the settings are in `plugins/HappyHour/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# When a happy hour begins every day, in the time of the server
times:
  - "18:00"
duration-minutes: 60
# 2.0 = double experience
experience: 2.0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
