# Dreams

Whoever sleeps through the night has a dream, and sometimes it comes true.

**[Download Dreams.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Dreams-v1.0/Dreams.jar)** · Category: World & Survival

## How it works

Sleep until the morning. You read what you dreamed, and some dreams give you a small effect for the new day. The dreams are in the config.yml, so you can write your own.

## Installation

1. Put `Dreams.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/Dreams/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The text, and if you like an effect with its seconds
dreams:
  - "You could fly over the mountains. | JUMP_BOOST 60"
  - "You found a cave full of diamonds. | HASTE 120"
  - "You ran faster than a horse. | SPEED 120"
  - "You lived under the sea with the dolphins. | WATER_BREATHING 300"
  - "You ate a whole cake on your own. | SATURATION 5"
  - "You were late for school again."
  - "A creeper wanted to be your friend."
  - "You forgot your pickaxe, but only the pickaxe."
nightmares:
  - "A warden looked for you the whole night. | DARKNESS 10"
  - "You fell and fell and never landed. | SLOWNESS 15"
  - "All your chests were empty."
# How many percent of all dreams are bad
nightmare-percent: 20
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
