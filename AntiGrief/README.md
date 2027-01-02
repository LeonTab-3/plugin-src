# AntiGrief

Creepers, endermen and jumping players no longer destroy the world.

**[Download AntiGrief.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AntiGrief-v1.0/AntiGrief.jar)** · Category: Storage & Protection

## How it works

Everything works as soon as the plugin is installed. Explosions of creepers still hurt, but the blocks stay. Turn each protection on or off in the config.yml.

## Installation

1. Put `AntiGrief.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/AntiGrief/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# true = protected
protect:
  # Explosions still hurt, but destroy no blocks
  creeper: true
  ghast: true
  wither: true
  tnt: false
  # Endermen take no blocks
  enderman: true
  # Jumping does not destroy fields
  fields: true
  # Explosions destroy no pictures and item frames
  pictures: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
