# VillagerTalk

Villagers talk to you when you walk past them, and they do not like to be hit.

**[Download VillagerTalk.jar](https://github.com/LeonTab-3/plugin-src/releases/download/VillagerTalk-v1.0/VillagerTalk.jar)** · Category: Chat & Social

## How it works

Walk through a village. Now and then a villager near you says something that fits the time and the weather. Change the lines in the config.yml to tell your own story.

## Installation

1. Put `VillagerTalk.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/VillagerTalk/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Seconds between two checks, and how many percent of them make a villager talk
seconds: 15
percent: 25
# {name} is the player
day:
  - "Hello {name}! Do you have some emeralds?"
  - "Nice weather for the harvest, {name}."
  - "Have you seen my cat?"
  - "I would never go into that cave."
  - "Hrmm."
  - "My neighbor works less than I do, but tell nobody."
night:
  - "It is late, {name}. Go home!"
  - "Did you hear that? Zombies!"
  - "I should be in my bed."
rain:
  - "My robe is all wet."
  - "At least the carrots are happy."
hit:
  - "Ouch! I will tell the iron golem."
  - "That costs you two emeralds more, {name}!"
  - "Help! {name} hits me!"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
