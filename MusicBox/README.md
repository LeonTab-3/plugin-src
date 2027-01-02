# MusicBox

Plays little songs with note block sounds, and you can write your own ones.

**[Download MusicBox.jar](https://github.com/LeonTab-3/plugin-src/releases/download/MusicBox-v1.0/MusicBox.jar)** · Category: Minigames & Events

## How it works

Only you hear the song. With no name you see the list of all songs.

## Installation

1. Put `MusicBox.jar` into the `plugins` folder of your server.
2. Restart the server.

## Requirements

- Paper 1.20.4 or newer
- Java 17, and 21 for Minecraft 1.20.5 and newer

## Commands

| Command | What it does | Usage |
|---|---|---|
| `/music` | Shows all songs, plays one or stops it | `/music, /music <song> or /music stop` |

## Configuration

After the first start the settings are in `plugins/MusicBox/config.yml`.

<details><summary>Default config.yml</summary>

```yaml
# Notes with their length: c d e f g a b, a capital letter is one octave higher, "#" makes it a half step higher.
# "-" is a pause. The number behind it is the length, without a number it is 1.
songs:
  joy: "e e f g g f e d c c d e e d d2 - e e f g g f e d c c d e d c c2"
  twinkle: "c c g g a a g2 f f e e d d c2 g g f f e e d2 g g f f e e d2 c c g g a a g2 f f e e d d c2"
  jacob: "c d e c c d e c e f g2 e f g2 g a g f e c g a g f e c c g c2 c g c2"
# Ticks for a note of the length 1
speed: 6
```

</details>

---

[All plugins](../README.md) · [All versions](https://github.com/LeonTab-3/plugin-src/releases)
