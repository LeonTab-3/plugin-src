# Prestige

Give all your levels away for a star next to your name and a bigger life.

**[Download Prestige.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Prestige-v1.0/Prestige.jar)** · Category: Economy & Rewards

## How it works

At level 50, `/prestige confirm` takes all your levels. You get a star next to your name and one more heart for good. The next star costs more, and there are five of them.

## Installation

1. Put `Prestige.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/prestige` | Shows what it costs or starts again with a star | `/prestige or /prestige confirm` |

## Configuration

After the first start the settings are in `plugins/Prestige/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Levels for the first star, and how many more for every other one
levels: 50
more-levels: 10
max-stars: 5
# Half hearts for every star
health: 2.0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
