package com.leontab.shapes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class ShapesPlugin extends JavaPlugin {

    private static final List<String> KINDS = List.of("circle", "disc", "ball", "dome", "pyramid", "cylinder");

    private final Map<UUID, List<Block>> last = new HashMap<>();
    private final Map<UUID, Material> lastMaterial = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    static boolean isIn(String kind, int x, int y, int z, int radius, int height) {
        double limit = (radius + 0.5) * (radius + 0.5);
        double inner = (radius - 0.5) * (radius - 0.5);
        int flat = x * x + z * z;
        int all = flat + y * y;
        return switch (kind) {
            case "disc" -> y == 0 && flat < limit;
            case "circle" -> y == 0 && flat < limit && flat >= inner;
            case "cylinder" -> y >= 0 && y < height && flat < limit && flat >= inner;
            case "ball" -> all < limit && all >= inner;
            case "dome" -> y >= 0 && all < limit && all >= inner;
            case "pyramid" -> y >= 0 && y <= radius && Math.max(Math.abs(x), Math.abs(z)) == radius - y;
            default -> false;
        };
    }

    private static int number(String text) {
        return text.matches("[1-9][0-9]{0,2}") ? Integer.parseInt(text) : 0;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || !(sender instanceof Player player)) {
            return false;
        }
        String kind = args[0].toLowerCase(Locale.ROOT);
        if (kind.equals("undo")) {
            undo(player);
            return true;
        }
        int radius = args.length > 1 ? number(args[1]) : 0;
        int height = args.length > 2 ? number(args[2]) : 5;
        if (!KINDS.contains(kind) || radius == 0 || height == 0 || args.length > 3) {
            return false;
        }
        int most = Math.max(1, Math.min(100, getConfig().getInt("max-radius", 30)));
        Material material = player.getInventory().getItemInMainHand().getType();
        if (!material.isBlock() || material.isAir() || material.hasGravity()) {
            player.sendMessage(ChatColor.RED + "Hold a block that does not fall down.");
        } else if (radius > most || height > 100) {
            player.sendMessage(ChatColor.RED + "The highest radius is " + most + ".");
        } else {
            int count = build(player, kind, radius, height, material);
            player.sendMessage(ChatColor.GREEN + "" + count + " blocks. Use /shape undo to take them away.");
        }
        return true;
    }

    private int build(Player player, String kind, int radius, int height, Material material) {
        Block middle = player.getLocation().getBlock();
        World world = middle.getWorld();
        List<Block> blocks = new ArrayList<>();
        int top = kind.equals("cylinder") ? height : radius;
        for (int y = kind.equals("ball") ? -radius : 0; y <= top; y++) {
            int now = middle.getY() + y;
            if (now < world.getMinHeight() || now >= world.getMaxHeight()) {
                continue;
            }
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (isIn(kind, x, y, z, radius, height) && middle.getRelative(x, y, z).getType().isAir()) {
                        blocks.add(middle.getRelative(x, y, z));
                    }
                }
            }
        }
        blocks.forEach(block -> block.setType(material, false));
        last.put(player.getUniqueId(), blocks);
        lastMaterial.put(player.getUniqueId(), material);
        return blocks.size();
    }

    private void undo(Player player) {
        List<Block> blocks = last.remove(player.getUniqueId());
        Material material = lastMaterial.remove(player.getUniqueId());
        if (blocks == null) {
            player.sendMessage(ChatColor.RED + "There is nothing to undo.");
            return;
        }
        // What somebody changed in between stays
        blocks.stream().filter(block -> block.getType() == material).forEach(block -> block.setType(Material.AIR));
        player.sendMessage(ChatColor.YELLOW + "The shape is gone.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return args.length != 1 ? List.of()
                : KINDS.stream().filter(kind -> kind.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
    }
}
