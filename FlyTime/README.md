# FlyTime

Players buy minutes in which they can fly.

**[Download FlyTime.jar](https://github.com/LeonTab-3/plugin-src/releases/download/FlyTime-v1.0/FlyTime.jar)** · Category: Economy & Rewards

## How it works

`/fly buy 5` costs five diamonds and gives ten minutes. Turn flying on and off with `/fly`, because the time only runs while it is on. You get a warning 30 seconds before the end.

## Installation

1. Put `FlyTime.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/fly` | Turns flying on or off, or buys more minutes | `/fly or /fly buy <amount>` |

## Configuration

After the first start the settings are in `plugins/FlyTime/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The item that players pay with, and how many minutes they get for one of it
currency: DIAMOND
minutes-per-item: 2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
