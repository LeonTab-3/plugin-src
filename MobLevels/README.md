# MobLevels

Monsters get stronger the further away they are from the spawn.

**[Download MobLevels.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MobLevels-v1.0/MobLevels.jar)** · Category: World & Survival

## How it works

Every 250 blocks away from the spawn, monsters are one level stronger. They have more health, hit harder and give more experience. New players are safe near the spawn, and strong ones find their challenge far away.

## Installation

1. Put `MobLevels.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/MobLevels/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# A monster gets one more level for every this many blocks away from the spawn
blocks-per-level: 250
max-level: 20
# What every level adds, in percent
health-per-level: 10
damage-per-level: 5
experience-per-level: 20
# Shows the level when a player looks at the monster
show-name: true
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
