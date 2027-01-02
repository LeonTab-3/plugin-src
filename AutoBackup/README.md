# AutoBackup

Saves a copy of your worlds as a zip file every few hours.

**[Download AutoBackup.jar](https://github.com/LeonTab-3/plugin-src/releases/download/AutoBackup-v1.0/AutoBackup.jar)** · Category: Staff & Server

## How it works

Every six hours all worlds are packed into a zip file, while everybody can go on playing. Only the newest five files stay. `/backupnow` makes one at once, for example before a big change.

## Installation

1. Put `AutoBackup.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/backupnow` | Makes a backup now | `/backupnow` |

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `autobackup.use` | Make a backup by command | op |

## Configuration

After the first start the settings are in `plugins/AutoBackup/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# 0 = only by command
hours: 6
# Older backups are deleted, so that the disk does not fill up
keep: 5
# Worlds to save. Empty = all
worlds: []
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
