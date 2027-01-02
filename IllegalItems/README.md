# IllegalItems

Finds items with impossible enchantments or stacks and repairs them.

**[Download IllegalItems.jar](https://github.com/LeonTab-3/plugin-src/releases/download/IllegalItems-v1.0/IllegalItems.jar)** · Category: Staff & Server

## How it works

The plugin looks at the items of the players again and again. Impossible enchantments and too big stacks are made normal, and items such as bedrock are taken away. The config.yml says what is allowed.

## Installation

1. Put `IllegalItems.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `illegalitems.bypass` | Can have every item | op |
| `illegalitems.alerts` | Is told about found items | op |

## Configuration

After the first start the settings are in `plugins/IllegalItems/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Removes these items completely, because nobody can get them without cheats
remove:
  - BEDROCK
  - BARRIER
  - COMMAND_BLOCK
  - CHAIN_COMMAND_BLOCK
  - REPEATING_COMMAND_BLOCK
  - END_PORTAL_FRAME
  - STRUCTURE_BLOCK
# Enchantments can be this many levels above the usual best level, in case other plugins give such items
extra-levels: 0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
