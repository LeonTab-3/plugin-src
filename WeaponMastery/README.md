# WeaponMastery

Every kind of weapon has its own level. The more you use it, the better you get.

**[Download WeaponMastery.jar](https://github.com/LeonTab-3/plugin-src/releases/download/WeaponMastery-v1.0/WeaponMastery.jar)** · Category: PvP & Combat

## How it works

Use your weapons. Swords, axes, bows and others each have an own level that grows with the damage you do. Every level adds 2 percent damage. `/mastery` shows yours.

## Installation

1. Put `WeaponMastery.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mastery` | Shows your levels | `/mastery` |

## Configuration

After the first start the settings are in `plugins/WeaponMastery/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Damage that you have to do for level 1. Level 2 needs four times as much, level 3 nine times and so on
damage-for-level-one: 200
percent-per-level: 2
max-level: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
