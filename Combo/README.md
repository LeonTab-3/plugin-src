# Combo

Counts your hits in a row. Every further hit is a bit stronger.

**[Download Combo.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Combo-v1.0/Combo.jar)** · Category: PvP & Combat

## How it works

Hit again within three seconds to keep the row going. Every hit does 5 percent more damage than the one before, up to 30 percent. When you get hit or wait too long, you start again.

## Installation

1. Put `Combo.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/Combo/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Percent more damage for every hit after the first one
percent: 5
max-percent: 30
# Seconds until the row ends
seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
