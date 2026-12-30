# Salary

Active players get paid every hour. Different groups can earn different amounts.

**[Download Salary.jar](https://github.com/LeonTab-3/plugin-src/releases/download/Salary-v1.0/Salary.jar)** · Category: Economy & Rewards

## How it works

Every group in the config.yml has the permission salary.<group>. Who has more than one gets the highest salary. Only minutes in which a player moves the head or walks are counted.

## Installation

1. Put `Salary.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Permissions

| Permission | What it allows | Default |
|---|---|---|
| `salary.vip` | Get the salary of the group vip | false |

## Configuration

After the first start the settings are in `plugins/Salary/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Active minutes until the next payment
minutes: 60
# Diamonds for everybody and for players with the permission salary.<group>
everybody: 1
groups:
  vip: 3
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
