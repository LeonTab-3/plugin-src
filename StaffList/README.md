# StaffList

Shows which team members are online, so players know whom they can ask.

**[Download StaffList.jar](https://github.com/LeonTab-3/plugin-src/releases/download/StaffList-v1.0/StaffList.jar)** · Category: Staff & Server

## How it works

Players that are vanished are left out for everybody who cannot see them.

## Installation

1. Put `StaffList.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/staff` | Shows the team | `/staff` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `stafflist.member` | Is listed in /staff | op |

## Configuration

After the first start the settings are in `plugins/StaffList/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Every role needs its own permission: stafflist.role.<name>. The first one that fits is shown
roles: [owner, admin, moderator, helper]
# For team members without one of these roles
other: team
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
