# SafeItems

Dropped treasures do not burn in lava and survive explosions.

**[Download SafeItems.jar](https://github.com/LeonTab-3/plugin-src/releases/download/SafeItems-v1.0/SafeItems.jar)** · Category: Storage & Protection

## How it works

There is nothing to do. When somebody drops a diamond into lava or dies next to a creeper, the valuable things stay. You choose in the config.yml what is valuable. The void still takes everything.

## Installation

1. Put `SafeItems.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/SafeItems/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# A star at the end stands for everything that begins like this
items: [DIAMOND*, NETHERITE*, ELYTRA, TOTEM_OF_UNDYING, NETHER_STAR, BEACON, ENCHANTED*, "*SHULKER_BOX", TRIDENT]
# Enchanted items are safe, no matter what they are
enchanted: true
# They wait for you for ever instead of five minutes
stay-forever: false
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
