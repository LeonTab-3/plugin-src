# MobBook

An album for all mobs that you have defeated, with a number for every kind.

**[Download MobBook.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MobBook-v1.0/MobBook.jar)** · Category: World & Survival

## How it works

Defeat monsters and animals, and they appear in `/mobbook` with a number. The first of a kind gives a diamond, and the hundredth and the thousandth give more.

## Installation

1. Put `MobBook.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/mobbook` | Opens your album | `/mobbook` |

## Configuration

After the first start the settings are in `plugins/MobBook/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Diamonds for the first mob of a kind, and for every step after it
first: 1
steps: [100, 1000]
step-diamonds: 5
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
