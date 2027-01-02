# WantedMob

Every day another monster is wanted. Killing it pays diamonds.

**[Download WantedMob.jar](https://github.com/LeonTab-3/plugin-src/releases/download/WantedMob-v1.0/WantedMob.jar)** · Category: Economy & Rewards

## How it works

`/wanted` shows which monster is wanted today. Every ten kills pay three diamonds, up to three times a day. Tomorrow it is another one.

## Installation

1. Put `WantedMob.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/wanted` | Shows the wanted monster | `/wanted` |

## Configuration

After the first start the settings are in `plugins/WantedMob/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
monsters: [ZOMBIE, SKELETON, SPIDER, CREEPER, ENDERMAN, WITCH, SLIME, DROWNED, HUSK, BLAZE, PIGLIN, PHANTOM]
# Diamonds are paid after this many kills
kills: 10
diamonds: 3
# How often a player can get the diamonds a day
times: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
