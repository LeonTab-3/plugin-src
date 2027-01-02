# BuildBattle

Everyone builds the same theme, then all players vote for the best building.

**[Download BuildBattle.jar](https://github.com/LeonTab-3/plugin-src/releases/download/BuildBattle-v1.0/BuildBattle.jar)** · Category: Minigames & Events

## How it works

Use `/buildbattle set` at a place with a lot of free air. Players put their items away and join with `/buildbattle`, then `/buildbattle start` begins. Everybody builds the same theme for five minutes, and afterwards all players visit every plot and vote.

## Installation

1. Put `BuildBattle.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/buildbattle` | Joins or leaves the game. Admins set the place of the plots, start and stop it. | `/buildbattle or /buildbattle set or /buildbattle start or /buildbattle stop` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `buildbattle.manage` | Set the plots, start and stop the game | op |

## Configuration

After the first start the settings are in `plugins/BuildBattle/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# How long everybody builds
build-minutes: 5
# How long everybody looks at one building
vote-seconds: 15
# The width of a plot. All plots are in one row, with some free blocks between them.
plot-size: 15
# How high players can build
height: 20
reward: DIAMOND 5
themes:
  - House
  - Dragon
  - Ship
  - Castle
  - Tree
  - Robot
  - Food
  - Animal
  - Spaceship
  - Bridge
  - Fountain
  - Car
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
