# LifeSteal

Kill players to steal their hearts.

**[Download LifeSteal.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LifeSteal-v1.0/LifeSteal.jar)** · Category: PvP & Combat

## How it works

Kill another player, and one of their hearts is yours for good. Nobody has more than 20 hearts or less than one. `/withdraw` turns a heart into an item that you can give away, and a right-click uses it.

## Installation

1. Put `LifeSteal.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/withdraw` | Turns one of your hearts into an item | `/withdraw` |

## Configuration

After the first start the settings are in `plugins/LifeSteal/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Hearts of a new player
start-hearts: 10
# Nobody falls below this. Killing somebody who has only this many hearts gives nothing.
min-hearts: 1
# Nobody gets more than this
max-hearts: 20
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
