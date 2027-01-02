# ExplosionHeal

Holes from explosions repair themselves after a while, block by block.

**[Download ExplosionHeal.jar](https://github.com/LeonTab-3/plugin-src/releases/download/ExplosionHeal-v1.0/ExplosionHeal.jar)** · Category: World & Survival

## How it works

After a creeper has exploded, the hole closes again block by block. It begins after 20 seconds. Chests and other blocks with items inside are not part of it. Turn on `tnt` in the config.yml to repair holes from TNT too.

## Installation

1. Put `ExplosionHeal.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/ExplosionHeal/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds until the first block comes back
seconds: 20
# Also TNT, not only creepers and other monsters
tnt: false
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
