# InviteOnly

Only invited players can join, and every player can invite some friends.

**[Download InviteOnly.jar](https://github.com/LeonTab-3/plugin-src/releases/download/InviteOnly-v1.0/InviteOnly.jar)** · Category: Staff & Server

## How it works

Turn it on with `/inviteonly on`. Everybody who was there before can still join, and new players need an invitation. Every player can invite three friends with `/invite <player>`.

## Installation

1. Put `InviteOnly.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/invite` | Invites a friend to the server | `/invite <player> or /invite list` |
| `/inviteonly` | Turns the invitations on or off for the server | `/inviteonly <on\|off>` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `inviteonly.invite` | Invite friends | true |
| `inviteonly.manage` | Turn it on or off, and invite as many as you want | op |

## Configuration

After the first start the settings are in `plugins/InviteOnly/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Without this everybody can join as usual. The command changes it.
enabled: false
# How many friends every player can invite
invites: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
