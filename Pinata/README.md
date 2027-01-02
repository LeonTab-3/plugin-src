# Pinata

A colorful pinata that everybody can hit until presents fall out.

**[Download Pinata.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Pinata-v1.0/Pinata.jar)** · Category: Minigames & Events

## How it works

Stand in a free place and use `/pinata start`. A colorful sheep appears there, and everybody hits it. Sweets fall out from time to time, and when it breaks there are presents for all. The more players are online, the more hits it takes.

## Installation

1. Put `Pinata.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/pinata` | Puts a pinata at your place, or removes it | `/pinata start or /pinata stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `pinata.manage` | Start and stop a pinata | op |

## Configuration

After the first start the settings are in `plugins/Pinata/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many hits it takes for every player who is online, and at least
hits-per-player: 15
min-hits: 20
# Falls out at every hit with this chance, in percent
sweets-chance: 30
sweets:
  - "COOKIE 2"
  - "SWEET_BERRIES 3"
  - "PUMPKIN_PIE 1"
  - "GOLD_NUGGET 4"
# All of this falls out at the end
presents:
  - "DIAMOND 3"
  - "EMERALD 5"
  - "GOLDEN_APPLE 2"
  - "EXPERIENCE_BOTTLE 8"
  - "CAKE 1"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
