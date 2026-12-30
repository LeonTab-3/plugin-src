# PvpRating

Every player has a rating like in chess. Beating strong players counts more.

**[Download PvpRating.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PvpRating-v1.0/PvpRating.jar)** · Category: PvP & Combat

## Installation

1. Put `PvpRating.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/rating` | 1 Shows your rating, the one of somebody else or the best ones with "top" | `/rating` |

## Configuration

After the first start the settings are in `plugins/PvpRating/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# A higher number means bigger steps
k: 32
# Kills of the same player within this many minutes do not count again
minutes: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
