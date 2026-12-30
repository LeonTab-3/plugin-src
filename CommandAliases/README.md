# CommandAliases

Create your own short commands that run others.

**[Download CommandAliases.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CommandAliases-v1.0/CommandAliases.jar)** · Category: Staff & Server

## How it works

The player runs the commands, so nobody can do more than before. If a real command has the same name, the alias wins.

## Installation

1. Put `CommandAliases.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/CommandAliases/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# {1}, {2} and so on are the words behind the command, {all} is everything
aliases:
  day: ["time set day"]
  night: ["time set night"]
  sun: ["weather clear"]
  hide: ["effect give @s invisibility 60"]
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
