# Playtime

Counts how long everyone plays and rewards it.

**[Download Playtime.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Playtime-v1.0/Playtime.jar)** · Category: Staff & Server

## How it works

Time counts while you play, but not while you only stand around. `/playtime` shows yours and `/playtime top` the longest. Every hour there is a small reward.

## Installation

1. Put `Playtime.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/playtime` | Shows how long you have played, or who has played the longest | `/playtime or /playtime top` |

## Configuration

After the first start the settings are in `plugins/Playtime/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes of playing for every reward. 0 = no rewards
reward-every-minutes: 60
reward: "DIAMOND 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
