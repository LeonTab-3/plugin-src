package com.leontab.bounty;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class BountyPlugin extends JavaPlugin implements Listener {

    private static final int LIST_SIZE = 10;

    private record Bounty(String name, int amount) {
    }

    private final Map<UUID, Bounty> bounties = new HashMap<>();
    private Material currency;
    private int minimum;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minimum = Math.max(1, getConfig().getInt("minimum", 1));
        String currencyName = getConfig().getString("currency", "DIAMOND");
        currency = Material.matchMaterial(currencyName);
        if (currency == null || !currency.isItem() || currency.isAir()) {
            getLogger().warning("Unknown currency " + currencyName + " in the config.yml, using DIAMOND.");
            currency = Material.DIAMOND;
        }

        dataFile = new File(getDataFolder(), "bounties.yml");
        loadBounties();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || (args.length == 1 && args[0].equalsIgnoreCase("list"))) {
            showList(sender);
            return true;
        }
        if (args.length != 2) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can set a bounty.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        if (target.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot set a bounty on yourself.");
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + args[1] + " is not a valid amount.");
            return true;
        }
        if (amount < minimum) {
            player.sendMessage(ChatColor.RED + "The smallest bounty is " + describe(minimum) + ".");
            return true;
        }

        ItemStack price = new ItemStack(currency);
        if (!player.getInventory().containsAtLeast(price, amount)) {
            player.sendMessage(ChatColor.RED + "You do not have " + describe(amount) + ".");
            return true;
        }
        price.setAmount(amount);
        player.getInventory().removeItem(price);

        Bounty old = bounties.get(target.getUniqueId());
        int total = amount + (old == null ? 0 : old.amount());
        bounties.put(target.getUniqueId(), new Bounty(target.getName(), total));
        saveBounties();

        Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " put " + describe(amount) + " on the head of "
                + target.getName() + ". Total: " + total);
        return true;
    }

    private void showList(CommandSender sender) {
        if (bounties.isEmpty()) {
            sender.sendMessage(ChatColor.GOLD + "There are no bounties right now.");
            return;
        }
        List<Bounty> sorted = new ArrayList<>(bounties.values());
        sorted.sort((a, b) -> Integer.compare(b.amount(), a.amount()));

        sender.sendMessage(ChatColor.GOLD + "Highest bounties:");
        for (Bounty bounty : sorted.subList(0, Math.min(LIST_SIZE, sorted.size()))) {
            sender.sendMessage(ChatColor.YELLOW + bounty.name() + ": " + describe(bounty.amount()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) {
            return;
        }
        Bounty bounty = bounties.remove(victim.getUniqueId());
        if (bounty == null) {
            return;
        }
        saveBounties();
        pay(killer, bounty.amount());
        Bukkit.broadcastMessage(ChatColor.GOLD + killer.getName() + " killed " + victim.getName() + " and earned "
                + describe(bounty.amount()) + "!");
    }

    private void pay(Player player, int amount) {
        int left = amount;
        while (left > 0) {
            ItemStack stack = new ItemStack(currency, Math.min(left, currency.getMaxStackSize()));
            left -= stack.getAmount();
            // Whatever does not fit into the inventory falls on the ground. Dead players lose what is in it.
            for (ItemStack rest : player.isDead() ? List.of(stack) : player.getInventory().addItem(stack).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    private String describe(int amount) {
        return amount + "x " + currency.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private void loadBounties() {
        ConfigurationSection all = read(dataFile).getConfigurationSection("bounties");
        if (all == null) {
            return;
        }
        for (String id : all.getKeys(false)) {
            bounties.put(UUID.fromString(id), new Bounty(all.getString(id + ".name"), all.getInt(id + ".amount")));
        }
    }

    private void saveBounties() {
        YamlConfiguration data = new YamlConfiguration();
        bounties.forEach((id, bounty) -> {
            data.set("bounties." + id + ".name", bounty.name());
            data.set("bounties." + id + ".amount", bounty.amount());
        });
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
