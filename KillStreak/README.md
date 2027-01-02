# KillStreak

Announces and rewards kill streaks.

**[Download KillStreak.jar](https://github.com/LeonTab-3/plugin-src/releases/download/KillStreak-v1.0/KillStreak.jar)** · Category: PvP & Combat

## How it works

Every kill without dying in between makes your row longer. At some numbers the whole server hears about it, and you get a reward. `/killstreak` shows your row and `/killstreak top` the best ones. Killing the same player again and again does not count.

## Installation

1. Put `KillStreak.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/killstreak` | Shows your kill streak or the best streaks of the server | `/killstreak [top]` |

## Configuration

After the first start the settings are in `plugins/KillStreak/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Killing the same player again within this many minutes does not count
same-victim-minutes: 5
# Ending a streak of at least this many kills is announced to everyone
announce-ended-from: 3
# What happens at which streak. "reward" can be left out.
milestones:
  3:
    message: "&e%player% &7is on a killing spree! &8(3 kills)"
  5:
    message: "&6%player% &7is unstoppable! &8(5 kills)"
    reward: GOLDEN_APPLE 2
  10:
    message: "&c%player% &7is a legend! &8(10 kills)"
    reward: DIAMOND 10
  20:
    message: "&4&l%player% &7is a god! &8(20 kills)"
    reward: NETHERITE_INGOT 1
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
