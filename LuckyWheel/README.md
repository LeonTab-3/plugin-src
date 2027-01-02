# LuckyWheel

Every player can turn a wheel once a day and always wins something.

**[Download LuckyWheel.jar](https://github.com/LeonTab-3/plugin-src/releases/download/LuckyWheel-v1.0/LuckyWheel.jar)** · Category: Economy & Rewards

## How it works

`/wheel` turns the wheel once a day, and you always win something. Put your own prizes into the config.yml.

## Installation

1. Put `LuckyWheel.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/wheel` | Turns the wheel | `/wheel` |

## Configuration

After the first start the settings are in `plugins/LuckyWheel/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# All prizes are equally likely. At least one is needed.
prizes:
  - "DIAMOND 1"
  - "IRON_INGOT 8"
  - "GOLD_INGOT 5"
  - "COOKED_BEEF 16"
  - "EXPERIENCE_BOTTLE 8"
  - "ENDER_PEARL 2"
  - "GOLDEN_APPLE 1"
  - "EMERALD 3"
  - "COOKIE 32"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
