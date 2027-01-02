# ServerGoals

Goals that the whole server reaches together, with a reward for everybody who helped.

**[Download ServerGoals.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ServerGoals-v1.0/ServerGoals.jar)** · Category: Minigames & Events

## How it works

All players work on the same goal, such as mining 5000 stones. `/goal` shows how much is done. At the end everybody who helped gets a reward, and the next goal begins.

## Installation

1. Put `ServerGoals.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/goal` | Shows the goal and how much is done | `/goal` |

## Configuration

After the first start the settings are in `plugins/ServerGoals/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The goals come one after another and then start again. Every line is what to do and how often:
# MINE (stone and ores), KILL (monsters) or FISH (caught fish and treasure)
goals:
  - MINE 5000
  - KILL 500
  - FISH 200
# For everybody who helped. Players who are offline get it when they come back.
reward: DIAMOND 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
