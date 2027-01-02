# TabDesign

Writes your own text above and below the player list.

**[Download TabDesign.jar](https://github.com/LeonTab-3/plugin-src/releases/download/TabDesign-v1.0/TabDesign.jar)** · Category: Chat & Social

## How it works

Write your lines into the config.yml. They appear above and below the list of players that opens with the tab key. Words such as `{online}` and `{ping}` are filled in and always up to date.

## Installation

1. Put `TabDesign.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Configuration

After the first start the settings are in `plugins/TabDesign/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# {online}, {max}, {name}, {ping} and {time} are replaced. Use & for colors.
header:
  - "&b&lMy Server"
  - "&7Hello {name}!"
footer:
  - "&7Players: &f{online}/{max}  &7Ping: &f{ping} ms"
  - "&7Time in the world: &f{time}"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
