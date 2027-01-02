# ChatGames

Small riddles in the chat with rewards for the fastest.

**[Download ChatGames.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ChatGames-v1.0/ChatGames.jar)** · Category: Minigames & Events

## How it works

Every ten minutes a small riddle appears in the chat, as long as at least two players are online. The first right answer wins a reward from the config.yml. `/chatgame` starts one at once.

## Installation

1. Put `ChatGames.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/chatgame` | Starts a riddle right now | `/chatgame` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `chatgames.start` | Start a riddle by command | op |

## Configuration

After the first start the settings are in `plugins/ChatGames/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes between two riddles
interval-minutes: 10
# No riddle while fewer players are online
min-players: 2
# Seconds to answer
answer-seconds: 60
# The fastest player gets one of these
rewards:
  - DIAMOND 1
  - GOLDEN_APPLE 1
  - EXPERIENCE_BOTTLE 8
  - IRON_INGOT 8
# Words for the scrambled word riddle
words:
  - creeper
  - diamond
  - netherite
  - enderman
  - villager
  - redstone
  - obsidian
  - skeleton
  - elytra
  - beacon
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
