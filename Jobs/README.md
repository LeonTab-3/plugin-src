# Jobs

Work as a miner, lumberjack, farmer or hunter and get paid.

**[Download Jobs.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Jobs-v1.0/Jobs.jar)** · Category: Economy & Rewards

## How it works

`/job miner` starts a job, and there are also lumberjack, farmer and hunter. Work as usual, and you get paid for every 15 ores, 40 logs, 50 ripe crops or 10 monsters. Blocks that players placed do not count.

## Installation

1. Put `Jobs.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/job` | Shows the jobs, or starts one | `/job or /job <miner\|lumberjack\|farmer\|hunter>` |

## Configuration

After the first start the settings are in `plugins/Jobs/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# What a player gets every time the work is done
pay: "EMERALD 1"
# How many ores, logs, ripe crops or monsters it takes
work:
  miner: 15
  lumberjack: 40
  farmer: 50
  hunter: 10
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
