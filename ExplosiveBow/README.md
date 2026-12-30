# ExplosiveBow

A bow whose arrows explode. Blocks stay whole if you want.

**[Download ExplosiveBow.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ExplosiveBow-v1.0/ExplosiveBow.jar)** · Category: Abilities, Gems & Items

## How it works

Craft it from a bow with TNT on all four sides and gunpowder in the corners.

## Installation

1. Put `ExplosiveBow.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/explosivebow` | Gives you or another player an explosive bow | `/explosivebow [player]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `explosivebow.give` | Get an explosive bow by command | op |

## Configuration

After the first start the settings are in `plugins/ExplosiveBow/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# TNT has 4
power: 2.0
# true = the explosions also destroy blocks
break-blocks: false
wait-seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
