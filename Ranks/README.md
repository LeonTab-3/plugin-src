# Ranks

Ranks in the chat that players earn by playing.

**[Download Ranks.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Ranks-v1.0/Ranks.jar)** · Category: Chat & Social

## How it works

Players get a rank in front of their name by playing: Member after 5 hours, Veteran after 50 and Legend after 200. `/rank set <player> <rank>` gives a special rank, and `/rank reset <player>` takes it away.

## Installation

1. Put `Ranks.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/rank` | Shows your rank, or gives somebody a special one | `/rank, /rank set <player> <rank> or /rank reset <player>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `ranks.manage` | Give players special ranks | op |

## Configuration

After the first start the settings are in `plugins/Ranks/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Players get these ranks after so many hours on the server
earned:
  Newbie: 0
  Member: 5
  Veteran: 50
  Legend: 200
# Colors of the ranks, and special ranks that only /rank set can give.
# All color names: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/ChatColor.html
colors:
  Newbie: GRAY
  Member: GREEN
  Veteran: BLUE
  Legend: GOLD
  VIP: LIGHT_PURPLE
  Admin: RED
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
