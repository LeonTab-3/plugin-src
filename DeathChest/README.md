# DeathChest

Keeps the items of dead players safe in a chest.

**[Download DeathChest.jar](https://github.com/LeonTab-3/plugin-src/releases/download/DeathChest-v1.0/DeathChest.jar)** · Category: World & Survival

## How it works

When you die, all your items go into a chest at that place. Only you can open it for five minutes, and after 30 minutes it drops everything. `/deathchest` tells you where it stands.

## Installation

1. Put `DeathChest.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/deathchest` | Shows where your death chests are | `/deathchest` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `deathchest.open.others` | Open the death chests of other players at any time | op |

## Configuration

After the first start the settings are in `plugins/DeathChest/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Minutes in which only the owner can open the chest. After that, everyone can.
protect-minutes: 5
# Minutes until the chest disappears and drops its items on the ground. 0 = never
expire-minutes: 30
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
