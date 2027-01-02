# PathMaker

Grass turns into a path where players walk again and again.

**[Download PathMaker.jar](https://github.com/LeonTab-3/plugin-src/releases/download/PathMaker-v1.0/PathMaker.jar)** · Category: World & Survival

## How it works

Just walk. Where players walk again and again, grass turns into dirt and later into a path. The steps on a place that nobody uses for an hour do not count any more. This way you see where roads are needed.

## Installation

1. Put `PathMaker.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/PathMaker/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Steps until grass becomes dirt, and again until it becomes a path
steps: 30
# The steps are forgotten when nobody walked there for so long
forget-minutes: 60
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
