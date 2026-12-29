package com.leontab.servergoals;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class ServerGoalsPlugin extends JavaPlugin implements Listener {

    private static final Set<Material> STONES = Set.of(Material.STONE, Material.GRANITE, Material.DIORITE,
            Material.ANDESITE, Material.DEEPSLATE, Material.TUFF, Material.NETHERRACK, Material.BLACKSTONE,
            Material.BASALT, Material.END_STONE, Material.ANCIENT_DEBRIS);
    private static final long SAVE_TICKS = 5 * 60 * 20;

    private final List<Goal> goals = new ArrayList<>();
    private final Set<UUID> helpers = new HashSet<>();
    private final Map<UUID, Integer> unpaid = new HashMap<>(); // How many rewards wait for players who are offline
    private ItemStack reward;
    private int current;
    private int done;
    private File dataFile;
    private boolean loaded; // Saving before that would delete everything in the file

    @Override
    public void onEnable() {
        loaded = false;
        saveDefaultConfig();
        goals.clear();
        for (String line : getConfig().getStringList("goals")) {
            Goal goal = Goal.parse(line);
            if (goal == null) {
                getLogger().warning("The goal \"" + line + "\" in the config.yml is wrong.");
            } else {
                goals.add(goal);
            }
        }
        if (goals.isEmpty()) {
            getLogger().warning("There is no goal in the config.yml, using MINE 5000.");
            goals.add(new Goal(Goal.Type.MINE, 5000));
        }
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        dataFile = new File(getDataFolder(), "progress.yml");
        load();
        loaded = true;
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::save, SAVE_TICKS, SAVE_TICKS);
    }

    @Override
    public void onDisable() {
        if (loaded) {
            save();
        }
    }

    private ItemStack parseReward(String line) {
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
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 5.");
        return new ItemStack(Material.DIAMOND, 5);
    }

    private Goal goal() {
        return goals.get(current);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            return false;
        }
        sender.sendMessage(ChatColor.GOLD + "Our goal: " + goal());
        sender.sendMessage(ChatColor.YELLOW + "" + done + " of " + goal().amount() + " done ("
                + 100L * done / goal().amount() + "%), " + helpers.size()
                + (helpers.size() == 1 ? " player" : " players") + " helped.");
        return true;
    }

    void help(Player player, Goal.Type type) {
        if (goal().type() != type || player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        helpers.add(player.getUniqueId());
        int quarterBefore = (int) (4L * done / goal().amount());
        done++;
        int quarter = (int) (4L * done / goal().amount());
        if (done >= goal().amount()) {
            finish();
        } else if (quarter > quarterBefore) {
            Bukkit.broadcastMessage(ChatColor.GOLD + "" + quarter * 25 + "% of our goal are done: " + goal());
        }
    }

    private void finish() {
        Bukkit.broadcastMessage(ChatColor.GOLD + "We did it! " + goal() + ". Everybody who helped gets a reward.");
        for (UUID id : helpers) {
            Player player = Bukkit.getPlayer(id);
            if (player == null || player.isDead()) {
                unpaid.merge(id, 1, Integer::sum);
            } else {
                pay(player, 1);
            }
        }
        helpers.clear();
        done = 0;
        current = (current + 1) % goals.size();
        save();
        Bukkit.broadcastMessage(ChatColor.YELLOW + "The next goal: " + goal());
    }

    private void pay(Player player, int times) {
        for (int i = 0; i < times; i++) {
            for (ItemStack rest : player.getInventory().addItem(reward.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
        player.sendMessage(ChatColor.GREEN + "You got a reward, because you helped with our goal.");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Material type = event.getBlock().getType();
        if (STONES.contains(type) || type.name().endsWith("_ORE")) {
            help(event.getPlayer(), Goal.Type.MINE);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity() instanceof Monster && event.getEntity().getKiller() != null) {
            help(event.getEntity().getKiller(), Goal.Type.KILL);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            help(event.getPlayer(), Goal.Type.FISH);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // A dead player gets it after the next join
        Integer times = player.isDead() ? null : unpaid.remove(player.getUniqueId());
        if (times != null) {
            save();
            pay(player, times);
        }
    }

    private void load() {
        helpers.clear();
        unpaid.clear();
        YamlConfiguration data = read(dataFile);
        current = Math.floorMod(data.getInt("goal"), goals.size());
        done = Math.max(0, Math.min(goal().amount() - 1, data.getInt("done")));
        data.getStringList("helpers").forEach(id -> helpers.add(UUID.fromString(id)));
        ConfigurationSection waiting = data.getConfigurationSection("unpaid");
        if (waiting != null) {
            for (String id : waiting.getKeys(false)) {
                unpaid.put(UUID.fromString(id), waiting.getInt(id));
            }
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        data.set("goal", current);
        data.set("done", done);
        data.set("helpers", helpers.stream().map(UUID::toString).toList());
        unpaid.forEach((id, times) -> data.set("unpaid." + id, times));
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
