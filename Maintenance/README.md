# Maintenance

Closes the server for everybody but the team.

**[Download Maintenance.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Maintenance-v1.0/Maintenance.jar)** · Category: Staff & Server

## How it works

`/maintenance on` closes the server, and everybody who is not in the team has to leave. They read your message when they try to join. `/maintenance off` opens it again. It stays closed after a restart.

## Installation

1. Put `Maintenance.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/maintenance` | Closes or opens the server | `/maintenance <on\|off> [message]` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `maintenance.manage` | Close and open the server | op |
| `maintenance.join` | Join while the server is closed | op |

## Configuration

After the first start the settings are in `plugins/Maintenance/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Colors work with &
message: "&eWe are working on the server. Please come back later!"
# Stays the same after a restart. The command changes it.
closed: false
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
