package com.leontab.jobs;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class JobsPlugin extends JavaPlugin implements Listener {

    // Marks logs that a player placed. The server forgets it when it restarts.
    private static final String PLACED = "jobs-placed";

    private final Map<Job, Integer> work = new EnumMap<>(Job.class);
    private NamespacedKey jobKey;
    private NamespacedKey doneKey; // How much of the current work is done
    private ItemStack pay;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        jobKey = new NamespacedKey(this, "job");
        doneKey = new NamespacedKey(this, "done");
        for (Job job : Job.values()) {
            work.put(job, Math.max(1, getConfig().getInt("work." + job.key(), 20)));
        }
        pay = parsePay(getConfig().getString("pay", "EMERALD 1"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    private ItemStack parsePay(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The pay \"" + line + "\" in the config.yml is wrong, using EMERALD 1.");
        return new ItemStack(Material.EMERALD);
    }

    Job jobOf(Player player) {
        return Job.find(player.getPersistentDataContainer().get(jobKey, PersistentDataType.STRING));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can work.");
            return true;
        }
        PersistentDataContainer data = player.getPersistentDataContainer();
        Job current = jobOf(player);
        if (args.length == 0) {
            for (Job job : Job.values()) {
                String progress = job == current
                        ? " (your job, " + data.getOrDefault(doneKey, PersistentDataType.INTEGER, 0) + " done)" : "";
                player.sendMessage((job == current ? ChatColor.GREEN : ChatColor.YELLOW) + job.key() + ChatColor.GRAY
                        + ": paid for every " + work.get(job) + " " + job.target + progress);
            }
            return true;
        }
        Job job = Job.find(args[0]);
        if (args.length != 1 || job == null) {
            return false;
        }
        if (job == current) {
            player.sendMessage(ChatColor.RED + "This already is your job.");
            return true;
        }
        data.set(jobKey, PersistentDataType.STRING, job.name());
        data.set(doneKey, PersistentDataType.INTEGER, 0);
        player.sendMessage(ChatColor.GREEN + "You are a " + job.key() + " now. You get paid for every "
                + work.get(job) + " " + job.target + ".");
        return true;
    }

    private void workDone(Player player, Job job) {
        if (jobOf(player) != job || player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        PersistentDataContainer data = player.getPersistentDataContainer();
        int done = data.getOrDefault(doneKey, PersistentDataType.INTEGER, 0) + 1;
        if (done >= work.get(job)) {
            done = 0;
            // An arrow can still kill after the hunter died. Dead players lose what is in their inventory.
            for (ItemStack rest : player.isDead() ? List.of(pay.clone())
                    : player.getInventory().addItem(pay.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
            player.sendMessage(ChatColor.GREEN + "Good work! You got paid.");
        }
        data.set(doneKey, PersistentDataType.INTEGER, done);
    }

    private static boolean isLog(Material type) {
        return type.name().endsWith("_LOG") || type.name().endsWith("_STEM") || type.name().endsWith("_WOOD");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        if (isLog(block.getType())) {
            block.setMetadata(PLACED, new FixedMetadataValue(this, true));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent event) {
        BlockState block = event.getBlockState();
        Material type = block.getType();
        if (type.name().endsWith("_ORE")) {
            // With Silk Touch the ore itself drops. It could be placed and mined again and again.
            if (!event.getItems().isEmpty()
                    && event.getItems().stream().noneMatch(item -> item.getItemStack().getType() == type)) {
                workDone(event.getPlayer(), Job.MINER);
            }
        } else if (isLog(type)) {
            if (event.getBlock().hasMetadata(PLACED)) {
                event.getBlock().removeMetadata(PLACED, this);
            } else {
                workDone(event.getPlayer(), Job.LUMBERJACK);
            }
        } else if (isRipeCrop(block)) {
            workDone(event.getPlayer(), Job.FARMER);
        }
    }

    // Sugar cane and cactus also have an age, but it says nothing about being ripe
    private static boolean isRipeCrop(BlockState block) {
        Material type = block.getType();
        return (type == Material.WHEAT || type == Material.CARROTS || type == Material.POTATOES
                || type == Material.BEETROOTS || type == Material.NETHER_WART || type == Material.COCOA)
                && block.getBlockData() instanceof Ageable crop && crop.getAge() == crop.getMaximumAge();
    }

    @EventHandler(ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity() instanceof Enemy && event.getEntity().getKiller() != null) {
            workDone(event.getEntity().getKiller(), Job.HUNTER);
        }
    }
}
