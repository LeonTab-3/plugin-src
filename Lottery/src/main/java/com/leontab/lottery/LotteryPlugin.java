package com.leontab.lottery;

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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Level;

public class LotteryPlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();
    private final Map<UUID, Integer> tickets = new LinkedHashMap<>();
    // Prizes of players who were offline when they won
    private final Map<UUID, Integer> unpaid = new HashMap<>();
    private Material currency;
    private int maxTickets;
    private int minParticipants;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxTickets = Math.max(1, getConfig().getInt("max-tickets", 32));
        minParticipants = Math.max(1, getConfig().getInt("min-participants", 2));
        String name = getConfig().getString("currency", "DIAMOND");
        currency = Material.matchMaterial(name);
        if (currency == null || !currency.isItem() || currency.isAir()) {
            getLogger().warning("Unknown currency " + name + " in the config.yml, using DIAMOND.");
            currency = Material.DIAMOND;
        }

        dataFile = new File(getDataFolder(), "lottery.yml");
        YamlConfiguration data = read(dataFile);
        load(data.getConfigurationSection("tickets"), tickets);
        load(data.getConfigurationSection("unpaid"), unpaid);

        getServer().getPluginManager().registerEvents(this, this);
        long interval = Math.max(1, getConfig().getLong("interval-minutes", 60)) * 60 * 20;
        getServer().getScheduler().runTaskTimer(this, this::draw, interval, interval);
    }

    private static void load(ConfigurationSection section, Map<UUID, Integer> target) {
        target.clear();
        if (section != null) {
            for (String id : section.getKeys(false)) {
                target.put(UUID.fromString(id), section.getInt(id));
            }
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        tickets.forEach((id, count) -> data.set("tickets." + id, count));
        unpaid.forEach((id, amount) -> data.set("unpaid." + id, amount));
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    int getPot() {
        return tickets.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("lotterydraw")) {
            if (!draw()) {
                sender.sendMessage(ChatColor.RED + "At least " + minParticipants + " players need a ticket.");
            }
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "In the pot: " + describe(getPot()) + ". Buy a ticket with /lottery buy.");
            if (sender instanceof Player player) {
                sender.sendMessage(ChatColor.GOLD + "Your tickets: " + tickets.getOrDefault(player.getUniqueId(), 0));
            }
            return true;
        }
        if (args.length > 2 || !args[0].equalsIgnoreCase("buy")) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can buy tickets.");
            return true;
        }
        try {
            buy(player, args.length == 2 ? Integer.parseInt(args[1]) : 1);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + args[1] + " is not a valid amount.");
        }
        return true;
    }

    private void buy(Player player, int amount) {
        int owned = tickets.getOrDefault(player.getUniqueId(), 0);
        if (amount < 1 || amount > maxTickets - owned) {
            player.sendMessage(ChatColor.RED + "You can have " + maxTickets + " tickets per round and already have "
                    + owned + ".");
            return;
        }
        if (!player.getInventory().containsAtLeast(new ItemStack(currency), amount)) {
            player.sendMessage(ChatColor.RED + "You do not have " + describe(amount) + ".");
            return;
        }
        player.getInventory().removeItem(new ItemStack(currency, amount));
        tickets.put(player.getUniqueId(), owned + amount);
        save();
        Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " bought " + amount
                + (amount == 1 ? " ticket" : " tickets") + ". In the pot: " + describe(getPot()));
    }

    /** Returns false when too few players take part. The tickets stay for the next draw. */
    boolean draw() {
        if (tickets.size() < minParticipants) {
            return false;
        }
        int pot = getPot();
        int number = random.nextInt(pot);
        UUID winner = null;
        for (Map.Entry<UUID, Integer> entry : tickets.entrySet()) {
            number -= entry.getValue();
            if (number < 0) {
                winner = entry.getKey();
                break;
            }
        }

        tickets.clear();
        Player online = Bukkit.getPlayer(winner);
        if (online == null) {
            unpaid.merge(winner, pot, Integer::sum);
        }
        // Saved before paying, so that a crash can never pay twice
        save();
        Bukkit.broadcastMessage(ChatColor.GOLD + Bukkit.getOfflinePlayer(winner).getName() + " won the lottery and gets "
                + describe(pot) + "!");
        if (online != null) {
            pay(online, pot);
        }
        return true;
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

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Integer amount = unpaid.remove(event.getPlayer().getUniqueId());
        if (amount != null) {
            save();
            pay(event.getPlayer(), amount);
            event.getPlayer().sendMessage(ChatColor.GOLD + "You won the lottery while you were away: " + describe(amount));
        }
    }

    private String describe(int amount) {
        return amount + "x " + currency.name().toLowerCase(Locale.ROOT).replace('_', ' ');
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
