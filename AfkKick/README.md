# AfkKick

Players who do nothing for a long time make room for others.

**[Download AfkKick.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AfkKick-v1.0/AfkKick.jar)** · Category: Staff & Server

## How it works

Moving in water or in a minecart does not count. Players have to look around, write or click.

## Installation

1. Put `AfkKick.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `afkkick.stay` | Never be kicked for doing nothing | op |

## Configuration

After the first start the settings are in `plugins/AfkKick/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
minutes: 20
# Only kick when at least this many percent of all places are taken. 0 for always.
only-when-full: 0
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
