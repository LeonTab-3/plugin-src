package com.leontab.quickedit;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class QuickEditPlugin extends JavaPlugin implements Listener {

    private static final int UNDOS = 10;

    private final Map<UUID, Block[]> corners = new HashMap<>();
    private final Map<UUID, Deque<List<BlockState>>> changes = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can stand in a corner.");
            return true;
        }
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (args.length == 1 && action.matches("[12]")) {
            Block block = player.getLocation().getBlock();
            corners.computeIfAbsent(player.getUniqueId(), id -> new Block[2])[action.equals("1") ? 0 : 1] = block;
            player.sendMessage(ChatColor.GREEN + "Corner " + action + ": " + block.getX() + " " + block.getY() + " "
                    + block.getZ());
        } else if (args.length == 1 && action.equals("undo")) {
            undo(player);
        } else if (args.length == 2 && action.equals("set")) {
            change(player, null, args[1]);
        } else if (args.length == 3 && action.equals("replace")) {
            change(player, args[1], args[2]);
        } else {
            return false;
        }
        return true;
    }

    private static Material read(Player player, String name) {
        Material material = Material.matchMaterial(name);
        if (material == null || !material.isBlock()) {
            player.sendMessage(ChatColor.RED + "There is no block called " + name + ".");
            return null;
        }
        return material;
    }

    private void change(Player player, String from, String to) {
        Material old = from == null ? null : read(player, from);
        Material type = from != null && old == null ? null : read(player, to);
        Block[] both = corners.get(player.getUniqueId());
        if (type == null) {
            return;
        }
        if (both == null || both[0] == null || both[1] == null || !both[0].getWorld().equals(both[1].getWorld())) {
            player.sendMessage(ChatColor.RED + "First choose two corners with /quickedit 1 and /quickedit 2.");
            return;
        }
        int x = Math.min(both[0].getX(), both[1].getX());
        int y = Math.min(both[0].getY(), both[1].getY());
        int z = Math.min(both[0].getZ(), both[1].getZ());
        int width = Math.abs(both[0].getX() - both[1].getX()) + 1;
        int height = Math.abs(both[0].getY() - both[1].getY()) + 1;
        int depth = Math.abs(both[0].getZ() - both[1].getZ()) + 1;
        long most = Math.max(1, Math.min(1_000_000, getConfig().getInt("max-blocks", 50_000)));
        if ((long) width * height * depth > most) {
            player.sendMessage(ChatColor.RED + "This is too big. " + most + " blocks are the most.");
            return;
        }
        List<BlockState> before = new ArrayList<>();
        for (int i = 0; i < width * height * depth; i++) {
            Block block = both[0].getWorld().getBlockAt(x + i % width, y + i / width / depth, z + i / width % depth);
            boolean isWanted = old == null ? block.getType() != type : block.getType() == old;
            // What is in a chest could not come back
            BlockState state = isWanted ? block.getState() : null;
            if (isWanted && !(state instanceof TileState)) {
                before.add(state);
                block.setType(type, false);
            }
        }
        if (!before.isEmpty()) {
            Deque<List<BlockState>> mine = changes.computeIfAbsent(player.getUniqueId(), id -> new ArrayDeque<>());
            mine.addFirst(before);
            if (mine.size() > UNDOS) {
                mine.removeLast();
            }
        }
        player.sendMessage(ChatColor.GREEN + "" + before.size() + " blocks changed.");
    }

    private void undo(Player player) {
        Deque<List<BlockState>> mine = changes.get(player.getUniqueId());
        if (mine == null || mine.isEmpty()) {
            player.sendMessage(ChatColor.RED + "There is nothing to take back.");
            return;
        }
        List<BlockState> before = mine.removeFirst();
        before.forEach(state -> state.update(true, false));
        player.sendMessage(ChatColor.YELLOW + "" + before.size() + " blocks are as they were.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        corners.remove(event.getPlayer().getUniqueId());
        changes.remove(event.getPlayer().getUniqueId());
    }
}
