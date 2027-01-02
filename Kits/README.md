# Kits

Sets of items that players can get again and again.

**[Download Kits.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Kits-v1.0/Kits.jar)** · Category: Economy & Rewards

## How it works

`/kit` shows all kits and `/kit <name>` gives you one. After that you have to wait for some time until you get the same kit again. Create your own kits in the config.yml, also some that only certain players get.

## Installation

1. Put `Kits.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/kit` | Shows all kits or gives you one | `/kit or /kit <name>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `kits.nocooldown` | Get kits without waiting | false |

## Configuration

After the first start the settings are in `plugins/Kits/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Add as many kits as you like. A name has only small letters, digits, - and _.
# With "restricted: true", only players with the permission kits.<name> get the kit.
kits:
  starter:
    cooldown-hours: 24
    items:
      - STONE_SWORD 1
      - STONE_PICKAXE 1
      - STONE_AXE 1
      - BREAD 16
      - TORCH 16
  builder:
    cooldown-hours: 12
    items:
      - OAK_PLANKS 64
      - STONE_BRICKS 64
      - GLASS 32
      - LADDER 16
  vip:
    cooldown-hours: 24
    restricted: true
    items:
      - DIAMOND 5
      - GOLDEN_APPLE 3
      - EXPERIENCE_BOTTLE 32
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
