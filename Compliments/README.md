# Compliments

Say something nice to a player, and both of you feel better for a while.

**[Download Compliments.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Compliments-v1.0/Compliments.jar)** · Category: Chat & Social

## How it works

`/compliment <player>` says something nice that everybody can read, and both of you get a small, good effect. After that you have to wait ten minutes. Add your own sentences to the config.yml.

## Installation

1. Put `Compliments.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/compliment` | Says something nice about a player | `/compliment <player>` |

## Configuration

After the first start the settings are in `plugins/Compliments/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes until you can do it again
wait: 10
compliments:
  - "%player% builds the nicest houses."
  - "Without %player% this server would be boring."
  - "%player% always has a torch for you."
  - "Even creepers like %player%."
  - "%player% shares the last piece of bread."
  - "Nobody digs as straight as %player%."
  - "%player% is worth more than a beacon."
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
