package com.leontab.randomdrops;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;

public class RandomDropsPlugin extends JavaPlugin implements Listener {

    private static final Set<String> CREATIVE_ONLY = Set.of("BEDROCK", "BARRIER", "LIGHT", "JIGSAW", "DEBUG_STICK",
            "STRUCTURE_BLOCK", "STRUCTURE_VOID", "COMMAND_BLOCK", "CHAIN_COMMAND_BLOCK", "REPEATING_COMMAND_BLOCK",
            "COMMAND_BLOCK_MINECART", "KNOWLEDGE_BOOK", "END_PORTAL_FRAME", "SPAWNER", "TRIAL_SPAWNER", "VAULT",
            "REINFORCED_DEEPSLATE", "PLAYER_HEAD", "BUNDLE");

    private final Map<Material, Material> drops = new EnumMap<>(Material.class);
    private boolean enabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enabled = getConfig().getBoolean("enabled", false);
        mix();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** A damaged file is kept under another name, because saving would overwrite all settings in it. */
    @Override
    public void saveConfig() {
        File file = new File(getDataFolder(), "config.yml");
        try {
            if (file.exists()) {
                new YamlConfiguration().load(file);
            }
        } catch (IOException | InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                getLogger().log(Level.SEVERE, "Could not read " + file + ", so nothing was saved.", e);
                return;
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        super.saveConfig();
    }

    /** The same seed always gives the same drops, so they stay the same after a restart. */
    private void mix() {
        List<String> never = getConfig().getStringList("never");
        List<Material> items = new ArrayList<>();
        for (Material material : Material.values()) {
            if (!material.isLegacy() && material.isItem() && !material.isAir()) {
                items.add(material);
            }
        }
        List<Material> results = new ArrayList<>(items);
        results.removeIf(material -> CREATIVE_ONLY.contains(material.name()) || material.name().endsWith("_SPAWN_EGG")
                || never.contains(material.name()));
        Collections.shuffle(results, new Random(getConfig().getLong("seed", 1)));
        drops.clear();
        for (int i = 0; i < items.size(); i++) {
            drops.put(items.get(i), results.get(i % results.size()));
        }
    }

    Material dropFor(Material original) {
        return drops.get(original);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Random drops are " + (enabled ? "on." : "off."));
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (args.length != 1 || !action.matches("on|off|shuffle")) {
            return false;
        }
        if (!sender.hasPermission("randomdrops.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            return true;
        }
        if (action.equals("shuffle")) {
            getConfig().set("seed", ThreadLocalRandom.current().nextLong());
            mix();
            Bukkit.broadcastMessage(ChatColor.GOLD + "All drops were mixed again!");
        } else {
            enabled = action.equals("on");
            getConfig().set("enabled", enabled);
            Bukkit.broadcastMessage(enabled ? ChatColor.GOLD + "Random drops are on! Every block drops something else."
                    : ChatColor.YELLOW + "Random drops are off.");
        }
        saveConfig();
        return true;
    }

    // Early, so that other plugins see the new items
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent event) {
        // The things inside a chest must stay what they are
        if (!enabled || event.getBlockState() instanceof Container) {
            return;
        }
        for (Item item : event.getItems()) {
            ItemStack before = item.getItemStack();
            Material result = drops.get(before.getType());
            if (result != null) {
                item.setItemStack(new ItemStack(result, Math.min(before.getAmount(), result.getMaxStackSize())));
            }
        }
    }
}
