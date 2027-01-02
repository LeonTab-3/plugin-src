# CaptureTheFlag

Two teams, two flags. Steal the other flag and bring it home.

**[Download CaptureTheFlag.jar](https://github.com/LeonTab-3/plugin-src/releases/download/CaptureTheFlag-v1.0/CaptureTheFlag.jar)** · Category: Minigames & Events

## How it works

Stand at two places and use `/ctf setflag red` and `/ctf setflag blue`. Players join with `/ctf`, and `/ctf start` splits them into two teams. Touch the other flag to take it and bring it to your own one. Three times win.

## Installation

1. Put `CaptureTheFlag.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/ctf` | Joins or leaves the next round, or manages the game | `/ctf, /ctf start, /ctf stop or /ctf setflag <red\|blue>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `ctf.manage` | Set the flags, start and stop a round | op |

## Configuration

After the first start the settings are in `plugins/CaptureTheFlag/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# The team that brings home the other flag this often wins
captures-to-win: 3
# Every winner gets this
reward: "DIAMOND 3"
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
