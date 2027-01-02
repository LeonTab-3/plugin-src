package com.leontab.notetuner;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Note;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public class NoteTunerPlugin extends JavaPlugin implements Listener {

    static final int NOTES = 25; // From 0 to 24
    private static final String[] NAMES = {"F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F"};

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** The notes begin with a low F sharp and have two octaves. */
    static String nameOf(int note) {
        String height = note < 12 ? "low " : note < 24 ? "middle " : "high ";
        return height + NAMES[note % 12] + " (" + note + ")";
    }

    static int lower(int note) {
        return Math.floorMod(note - 1, NOTES);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.NOTE_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !(block.getBlockData() instanceof NoteBlock data)) {
            return;
        }
        Player player = event.getPlayer();
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && player.isSneaking() && event.getItem() == null) {
            event.setCancelled(true);
            data.setNote(new Note(lower(data.getNote().getId())));
            block.setBlockData(data);
            player.playNote(block.getLocation(), data.getInstrument(), data.getNote());
        }
        // The server tunes it after this event
        getServer().getScheduler().runTask(this, () -> show(player, block));
    }

    private void show(Player player, Block block) {
        if (block.getBlockData() instanceof NoteBlock data) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.AQUA + "Note: "
                    + nameOf(data.getNote().getId())));
        }
    }
}
