# MusicalChairs

When the music stops, everybody needs a chair. But there is always one too few.

**[Download MusicalChairs.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MusicalChairs-v1.0/MusicalChairs.jar)** · Category: Minigames & Events

## How it works

Players join with `/musicalchairs`. Stand on flat, free ground and use `/musicalchairs start`. Run while the music plays. When it stops, right-click a stair to sit down. There is always one too few, and who has none is out.

## Installation

1. Put `MusicalChairs.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/musicalchairs` | Joins or leaves the next game, or starts and stops one | `/musicalchairs, /musicalchairs start or /musicalchairs stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `musicalchairs.manage` | Start and stop a game | op |

## Configuration

After the first start the settings are in `plugins/MusicalChairs/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long the music plays, in seconds. The time is random every round.
shortest-music: 5
longest-music: 14
# The winner gets this
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
