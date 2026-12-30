# QuizShow

Stand on the field with the right answer before the wrong fields disappear.

**[Download QuizShow.jar](https://github.com/LeonTab-3/plugin-src/releases/download/QuizShow-v1.0/QuizShow.jar)** · Category: Minigames & Events

## How it works

Red, yellow and blue stand for the three answers. Who stands on a wrong field falls and is out. The last players win. When everybody would fall at once, the question does not count. Everybody joins with /quizshow and needs an empty inventory. The team starts the round with /quizshow start. Without own places from /quizshow addspawn it begins where the starting player stands.

## Installation

1. Put `QuizShow.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/quizshow` | Joins or leaves the next round, or manages the game | `/quizshow, or /quizshow <start\|stop\|addspawn\|clearspawns>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `quizshow.manage` | Start and stop a round and set its places | op |

## Configuration

After the first start the settings are in `plugins/QuizShow/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
seconds-to-think: 10
# Question | right answer | wrong answer | wrong answer
questions:
  - "How many hearts does a player have? | 10 | 8 | 20"
  - "Which mob is afraid of cats? | Creeper | Zombie | Enderman"
  - "What do you need for a portal to the Nether? | Obsidian | Bedrock | Netherrack"
  - "Which ore needs an iron pickaxe? | Diamond | Coal | Iron"
  - "How many blocks of iron does an iron golem need? | 4 | 5 | 3"
  - "What do villagers want for their trades? | Emeralds | Diamonds | Gold"
  - "Which animal gives you wool? | Sheep | Goat | Cow"
  - "How many eyes of ender does the portal to the End have? | 12 | 10 | 16"
  - "What does a cow drop? | Leather | Feather | String"
  - "How far does water flow on flat ground? | 7 blocks | 5 blocks | 10 blocks"
  - "How many obsidian blocks does the smallest portal need? | 10 | 14 | 12"
  - "What happens to a pig that is hit by lightning? | Zombified piglin | Hoglin | Nothing"
# The longest time of a round
seconds: 600
# For the winner
reward: "DIAMOND 5"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
