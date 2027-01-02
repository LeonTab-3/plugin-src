# FishingContest

Whoever catches the heaviest fish wins.

**[Download FishingContest.jar](https://github.com/LeonTab-3/plugin-src/releases/download/FishingContest-v1.0/FishingContest.jar)** · Category: Minigames & Events

## How it works

`/fishing start` begins a contest for ten minutes. Everybody fishes where they want, and every fish gets a weight. `/fishing` shows the best catches. The heaviest fish wins.

## Installation

1. Put `FishingContest.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/fishing` | Shows the best catches, or starts and stops a contest | `/fishing, /fishing start or /fishing stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `fishingcontest.manage` | Start and stop a contest | op |

## Configuration

After the first start the settings are in `plugins/FishingContest/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
minutes: 10
# What the winner gets
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
