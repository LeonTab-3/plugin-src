# Homes

Save places as homes and teleport back to them.

**[Download Homes.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Homes-v1.0/Homes.jar)** · Category: Teleport & Travel

## How it works

`/sethome` saves where you stand, and `/home` takes you back. With a name, such as `/sethome farm`, you can have up to three. Stand still for three seconds before the teleport.

## Installation

1. Put `Homes.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/sethome` | Saves the place where you stand | `/sethome [name]` |
| `/home` | Teleports you to a home | `/home [name]` |
| `/delhome` | Deletes a home | `/delhome <name>` |
| `/homes` | Lists your homes | `/homes` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `homes.unlimited` | Save as many homes as you like | op |

## Configuration

After the first start the settings are in `plugins/Homes/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How many homes a player can have
max-homes: 3
# Seconds a player has to stand still before the teleport. 0 = at once
wait-seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
