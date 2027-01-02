# CustomEnchants

Four new enchantments for tools and swords.

**[Download CustomEnchants.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CustomEnchants-v1.0/CustomEnchants.jar)** · Category: Abilities, Gems & Items

## How it works

`/cenchant` shows the four enchantments: one smelts ores at once, one puts mined items into your inventory, one heals you after a kill, and one poisons. Hold the item and use `/cenchant <name>` to add one for some levels.

## Installation

1. Put `CustomEnchants.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/cenchant` | Shows the enchantments or puts one on the item in your hand | `/cenchant or /cenchant <name>` |

## Configuration

After the first start the settings are in `plugins/CustomEnchants/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many experience levels every enchantment costs. 0 = nobody can get it
costs:
  smelting: 20
  telekinesis: 15
  vampire: 25
  venom: 15
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
