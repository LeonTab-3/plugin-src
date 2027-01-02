# Duel

Fair fights between two players without losing any items.

**[Download Duel.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Duel-v1.0/Duel.jar)** · Category: Minigames & Events

## How it works

Challenge somebody with `/duel <player>`, and they answer with `/duel accept <player>`. After five seconds the fight begins. Nobody loses items, and both are as healthy as before when it is over.

## Installation

1. Put `Duel.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/duel` | Challenges a player or accepts a challenge | `/duel <player> or /duel accept <player>` |

## Configuration

After the first start the settings are in `plugins/Duel/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds until a challenge expires
request-seconds: 60
# Seconds before the fight begins
countdown-seconds: 5
# A duel without a winner ends in a draw after this many minutes
max-minutes: 5
# Whoever moves further than this many blocks away from the start loses
radius: 40
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
