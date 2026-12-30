package com.leontab.piano;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Locale;

class Keys extends Menu {

    enum Voice {
        PIANO(Material.NOTE_BLOCK, Sound.BLOCK_NOTE_BLOCK_HARP), BASS(Material.OAK_PLANKS, Sound.BLOCK_NOTE_BLOCK_BASS),
        BELL(Material.GOLD_BLOCK, Sound.BLOCK_NOTE_BLOCK_BELL), FLUTE(Material.CLAY, Sound.BLOCK_NOTE_BLOCK_FLUTE),
        CHIME(Material.PACKED_ICE, Sound.BLOCK_NOTE_BLOCK_CHIME), GUITAR(Material.WHITE_WOOL,
                Sound.BLOCK_NOTE_BLOCK_GUITAR),
        XYLOPHONE(Material.BONE_BLOCK, Sound.BLOCK_NOTE_BLOCK_XYLOPHONE),
        BANJO(Material.HAY_BLOCK, Sound.BLOCK_NOTE_BLOCK_BANJO), BIT(Material.EMERALD_BLOCK,
        Sound.BLOCK_NOTE_BLOCK_BIT);

        final Material icon;
        final Sound sound;

        Voice(Material icon, Sound sound) {
            this.icon = icon;
            this.sound = sound;
        }
    }

    // Half steps above F sharp, the lowest note of a note block. The keys begin with G
    private static final int[] WHITE = {1, 3, 5, 6, 8, 10, 11, 13, 15};
    private static final int[] BLACK = {2, 4, -1, 7, 9, -1, 12, 14, -1};
    private static final String[] NAMES = {"F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F"};

    Voice voice = Voice.PIANO;

    Keys() {
        super(4, "Piano");
        draw();
    }

    private void draw() {
        for (Voice each : Voice.values()) {
            set(each.ordinal(), each.icon, each.name().charAt(0) + each.name().substring(1).toLowerCase(Locale.ROOT),
                    each == voice ? ChatColor.GREEN + "You play this" : ChatColor.GRAY + "Click to change");
        }
        for (int column = 0; column < 9; column++) {
            if (BLACK[column] >= 0) {
                set(18 + column, Material.BLACK_CONCRETE, NAMES[BLACK[column] % 12]);
            }
            set(27 + column, Material.WHITE_CONCRETE, NAMES[WHITE[column] % 12]);
        }
    }

    /** Returns the half steps of a key, or -1. */
    static int note(int slot) {
        return slot < 18 ? -1 : slot < 27 ? BLACK[slot - 18] : WHITE[slot - 27];
    }

    static float pitch(int note) {
        return (float) Math.pow(2, (note - 12) / 12.0);
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot < Voice.values().length) {
            voice = Voice.values()[slot];
            draw();
        } else if (note(slot) >= 0) {
            player.getWorld().playSound(player.getLocation(), voice.sound, 1, pitch(note(slot)));
        }
    }
}
