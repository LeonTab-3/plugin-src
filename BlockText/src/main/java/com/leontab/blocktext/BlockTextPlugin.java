package com.leontab.blocktext;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class BlockTextPlugin extends JavaPlugin {

    private static final int MOST = 30;
    // Every letter has five rows. Every row is a number with five bits
    private static final Map<Character, int[]> FONT = new HashMap<>();

    static {
        String[] letters = {"A 14 17 31 17 17", "B 30 17 30 17 30", "C 15 16 16 16 15", "D 30 17 17 17 30",
                "E 31 16 30 16 31", "F 31 16 30 16 16", "G 15 16 19 17 15", "H 17 17 31 17 17", "I 14 4 4 4 14",
                "J 7 2 2 18 12", "K 17 18 28 18 17", "L 16 16 16 16 31", "M 17 27 21 17 17", "N 17 25 21 19 17",
                "O 14 17 17 17 14", "P 30 17 30 16 16", "Q 14 17 21 18 13", "R 30 17 30 18 17", "S 15 16 14 1 30",
                "T 31 4 4 4 4", "U 17 17 17 17 14", "V 17 17 17 10 4", "W 17 17 21 27 17", "X 17 10 4 10 17",
                "Y 17 10 4 4 4", "Z 31 2 4 8 31", "0 14 19 21 25 14", "1 4 12 4 4 14", "2 30 1 14 16 31",
                "3 30 1 14 1 30", "4 18 18 31 2 2", "5 31 16 30 1 30", "6 14 16 30 17 14", "7 31 1 2 4 4",
                "8 14 17 14 17 14", "9 14 17 15 1 14", ". 0 0 0 0 4", "! 4 4 4 0 4", "? 14 1 6 0 4", "- 0 0 14 0 0",
                ": 0 4 0 4 0"};
        for (String letter : letters) {
            String[] parts = letter.split(" ");
            FONT.put(parts[0].charAt(0), Arrays.stream(parts).skip(1).mapToInt(Integer::parseInt).toArray());
        }
        FONT.put(' ', new int[5]);
    }

    private final Map<UUID, Map<Block, BlockData>> last = new HashMap<>();

    /** Returns five lines with # for a block, or null if a letter is missing. */
    static List<String> draw(String text) {
        List<String> lines = new ArrayList<>();
        for (int row = 0; row < 5; row++) {
            StringBuilder line = new StringBuilder();
            for (char letter : text.toUpperCase(Locale.ROOT).toCharArray()) {
                int[] rows = FONT.get(letter);
                if (rows == null) {
                    return null;
                }
                for (int bit = 4; bit >= 0; bit--) {
                    line.append((rows[row] >> bit & 1) == 1 ? '#' : ' ');
                }
                line.append(' ');
            }
            lines.add(line.toString());
        }
        return lines;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || !(sender instanceof Player player)) {
            return false;
        }
        String text = String.join(" ", args);
        if (text.equalsIgnoreCase("undo")) {
            Map<Block, BlockData> before = last.remove(player.getUniqueId());
            if (before != null) {
                before.forEach((block, data) -> block.setBlockData(data));
            }
            player.sendMessage(before == null ? ChatColor.RED + "There is nothing to undo."
                    : ChatColor.YELLOW + "The text is gone.");
            return true;
        }
        Material material = player.getInventory().getItemInMainHand().getType();
        List<String> lines = draw(text);
        if (!material.isBlock() || material.isAir()) {
            player.sendMessage(ChatColor.RED + "Hold a block in your hand.");
        } else if (lines == null) {
            player.sendMessage(ChatColor.RED + "Use only letters, numbers and . ! ? - :");
        } else if (text.length() > MOST) {
            player.sendMessage(ChatColor.RED + "More than " + MOST + " letters are too much.");
        } else {
            write(player, lines, material);
            player.sendMessage(ChatColor.GREEN + "Done. Use /blocktext undo to take it away.");
        }
        return true;
    }

    static BlockFace front(float yaw) {
        BlockFace[] faces = {BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST};
        return faces[Math.floorMod(Math.round(yaw / 90), 4)];
    }

    private void write(Player player, List<String> lines, Material material) {
        BlockFace front = front(player.getLocation().getYaw());
        Block corner = player.getLocation().getBlock().getRelative(front, 2).getRelative(0, 4, 0);
        Map<Block, BlockData> before = new HashMap<>();
        for (int row = 0; row < lines.size(); row++) {
            for (int column = 0; column < lines.get(row).length(); column++) {
                if (lines.get(row).charAt(column) == '#') {
                    // The right side of north is east
                    Block block = corner.getRelative(-front.getModZ() * column, -row, front.getModX() * column);
                    before.put(block, block.getBlockData());
                    block.setType(material);
                }
            }
        }
        last.put(player.getUniqueId(), before);
    }
}
