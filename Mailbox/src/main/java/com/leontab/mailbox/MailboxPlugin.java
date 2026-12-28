package com.leontab.mailbox;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class MailboxPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, List<Mail>> mailboxes = new HashMap<>();
    private File dataFile;
    private int maxMails;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxMails = Math.max(1, getConfig().getInt("max-mails", 20));
        dataFile = new File(getDataFolder(), "mails.yml");
        mailboxes.clear();
        try {
            load();
        } catch (IOException | InvalidConfigurationException e) {
            // Going on would overwrite the file and delete everyone's items
            getLogger().log(Level.SEVERE, "Could not read " + dataFile + ". Fix or remove it and restart.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void load() throws IOException, InvalidConfigurationException {
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration data = new YamlConfiguration();
        data.load(dataFile);
        for (String player : data.getKeys(false)) {
            ConfigurationSection box = data.getConfigurationSection(player);
            List<Mail> mails = new ArrayList<>();
            for (String number : box.getKeys(false)) {
                mails.add(new Mail(box.getString(number + ".sender"), box.getString(number + ".text"),
                        box.getItemStack(number + ".item")));
            }
            mailboxes.put(UUID.fromString(player), mails);
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        mailboxes.forEach((player, mails) -> {
            for (int i = 0; i < mails.size(); i++) {
                String path = player + "." + i;
                data.set(path + ".sender", mails.get(i).sender());
                data.set(path + ".text", mails.get(i).text());
                data.set(path + ".item", mails.get(i).item());
            }
        });
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    int countMails(UUID player) {
        return mailboxes.getOrDefault(player, List.of()).size();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a mailbox.");
            return true;
        }
        if (args.length == 0) {
            open(player);
        } else if (args[0].equalsIgnoreCase("send") && args.length >= 3) {
            send(player, args[1], String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
        } else if (args[0].equalsIgnoreCase("item") && args.length == 2) {
            send(player, args[1], null);
        } else {
            return false;
        }
        return true;
    }

    private static OfflinePlayer findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online;
        }
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(player.getName())) {
                return player;
            }
        }
        return null;
    }

    /** Sends the item in the hand if the text is null. */
    private void send(Player player, String name, String text) {
        OfflinePlayer receiver = findPlayer(name);
        ItemStack item = text == null ? player.getInventory().getItemInMainHand().clone() : null;
        if (receiver == null) {
            player.sendMessage(ChatColor.RED + name + " has never been here.");
        } else if (receiver.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You cannot send mail to yourself.");
        } else if (item != null && item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the item that you want to send.");
        } else if (countMails(receiver.getUniqueId()) >= maxMails) {
            player.sendMessage(ChatColor.RED + "The mailbox of " + receiver.getName() + " is full.");
        } else {
            if (item != null) {
                player.getInventory().setItemInMainHand(null);
            }
            mailboxes.computeIfAbsent(receiver.getUniqueId(), id -> new ArrayList<>())
                    .add(new Mail(player.getName(), text, item));
            save();
            player.sendMessage(ChatColor.GREEN + "Sent to " + receiver.getName() + ".");
            if (receiver.getPlayer() != null) {
                tellAboutMail(receiver.getPlayer());
            }
        }
    }

    private void open(Player player) {
        List<Mail> mails = mailboxes.get(player.getUniqueId());
        if (mails == null) {
            player.sendMessage(ChatColor.YELLOW + "Your mailbox is empty.");
            return;
        }
        boolean full = false;
        for (Iterator<Mail> iterator = mails.iterator(); iterator.hasNext(); ) {
            Mail mail = iterator.next();
            if (mail.item() == null) {
                player.sendMessage(ChatColor.GOLD + mail.sender() + ": " + ChatColor.WHITE + mail.text());
            } else if (player.getInventory().firstEmpty() == -1) {
                full = true;
                continue; // Stays in the mailbox
            } else {
                player.getInventory().addItem(mail.item());
                player.sendMessage(ChatColor.GOLD + mail.sender() + " sent you an item.");
            }
            iterator.remove();
        }
        if (mails.isEmpty()) {
            mailboxes.remove(player.getUniqueId());
        }
        save();
        if (full) {
            player.sendMessage(ChatColor.RED + "Your inventory is full. Make room and open your mail again.");
        }
    }

    private void tellAboutMail(Player player) {
        int count = countMails(player.getUniqueId());
        if (count > 0) {
            player.sendMessage(ChatColor.GOLD + "You have mail (" + count + "). Open it with /mail.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        tellAboutMail(event.getPlayer());
    }
}
