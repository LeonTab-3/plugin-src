# EntityLimit

Stops farms with too many animals, monsters or armor stands in one chunk.

**[Download EntityLimit.jar](https://github.com/LeonTab-3/plugin-src/releases/download/EntityLimit-v1.0/EntityLimit.jar)** · Category: Staff & Server

## How it works

When a chunk has 40 living things of one kind, no more of them appear there, and animals do not get babies. Villagers and some others have their own limits. Animals that are already there stay.

## Installation

1. Put `EntityLimit.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/EntityLimit/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The most living things of one kind in a single chunk
limit: 40
# Other limits for some kinds
limits:
  VILLAGER: 20
  ARMOR_STAND: 60
  BEE: 25
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
