# Back

Go back to the place where you died or teleported away.

**[Download Back.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Back-v1.0/Back.jar)** · Category: Teleport & Travel

## How it works

After a death or a teleport, `/back` takes you to where you were before. Stand still for three seconds, because moving or getting hurt stops it. Places where you fell into the void are left out.

## Installation

1. Put `Back.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/back` | Takes you back to your last place | `/back` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `back.use` | Use /back | true |

## Configuration

After the first start the settings are in `plugins/Back/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Go back to the place of your last death
deaths: true
# Go back to where you were before a teleport, for example with /home or /spawn
teleports: true
# How long you have to stand still first. 0 = no waiting
wait-seconds: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
