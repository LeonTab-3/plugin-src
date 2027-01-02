# RottenLeather

Smelt rotten flesh to leather and a few more useful things that a furnace should do.

**[Download RottenLeather.jar](https://github.com/LeonTab-3/plugin-src/releases/download/RottenLeather-v1.0/RottenLeather.jar)** · Category: World & Survival

## How it works

Put rotten flesh into a furnace, and you get leather. Gravel becomes flint, sugar cane becomes paper, and there is more. All recipes are in the config.yml, and you can add your own.

## Installation

1. Put `RottenLeather.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/RottenLeather/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# "input = result", seconds are the same for all
seconds: 10
recipes:
  - "ROTTEN_FLESH = LEATHER"
  - "GRAVEL = FLINT"
  - "GLASS_BOTTLE = GLASS"
  - "SUGAR_CANE = PAPER"
  - "COBBLED_DEEPSLATE = DEEPSLATE"
  - "WET_SPONGE = SPONGE"
  - "IRON_BARS = IRON_NUGGET"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
