# GuessTheBuild

One player builds a word, all others guess it in the chat. Then it is the next one's turn.

**[Download GuessTheBuild.jar](https://github.com/LeonTab-3/plugin-src/releases/download/GuessTheBuild-v1.0/GuessTheBuild.jar)** · Category: Minigames & Events

## How it works

Everybody builds once. The first right answer gives three points, the second two and all others one. The builder gets a point for everyone who knew it. After half of the time the first letter is shown. Everybody joins with /guessthebuild and needs an empty inventory. The team starts the round with /guessthebuild start. Without own places from /guessthebuild addspawn it begins where the starting player stands.

## Installation

1. Put `GuessTheBuild.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/guessthebuild` | Joins or leaves the next round, or manages the game | `/guessthebuild, or /guessthebuild <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `guessthebuild.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/GuessTheBuild/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The time for one word
build-seconds: 90
words:
  - house
  - tree
  - car
  - ship
  - castle
  - bridge
  - flower
  - snake
  - robot
  - rocket
  - apple
  - sword
  - fish
  - bed
  - chair
  - train
  - heart
  - cake
  - tower
  - snowman
  - mushroom
  - airplane
  - spider
  - dragon
  - pizza
  - umbrella
  - table
  - lamp
  - crown
  - key
# The longest time of a round
seconds: 3600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
