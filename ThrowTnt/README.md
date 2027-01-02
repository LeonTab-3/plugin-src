# ThrowTnt

Right-click into the air with TNT to throw it.

**[Download ThrowTnt.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ThrowTnt-v1.0/ThrowTnt.jar)** · Category: Abilities, Gems & Items

## How it works

Hold TNT and right-click into the air, and it flies. A right-click on a block still places it. Blocks stay whole unless you change that in the config.yml.

## Installation

1. Put `ThrowTnt.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `throwtnt.use` | Throw TNT | true |

## Configuration

After the first start the settings are in `plugins/ThrowTnt/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Whether thrown TNT destroys blocks. It always hurts players and animals.
break-blocks: false
# How fast it flies. 1 is about as far as eight blocks.
speed: 1.0
cooldown-seconds: 2
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
