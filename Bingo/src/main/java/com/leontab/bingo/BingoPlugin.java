package com.leontab.bingo;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Items only have to be in the inventory once. They are not taken away. */
public class BingoPlugin extends JavaPlugin implements Listener {

    // The card fills the middle of a menu with three rows
    private static final int[] SLOTS = {3, 4, 5, 12, 13, 14, 21, 22, 23};

    private static class CardMenu implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private final List<Material> pool = new ArrayList<>();
    private final Map<UUID, Set<Material>> found = new HashMap<>();
    // Items that a player already had at the start. They only count after the player had none of them.
    private final Map<UUID, Set<Material>> owned = new HashMap<>();
    private ItemStack reward;
    private BingoCard card; // null = no round

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Set<Material> materials = new LinkedHashSet<>(); // Without duplicates
        for (String name : getConfig().getStringList("items")) {
            Material material = Material.matchMaterial(name);
            if (material == null || material.isAir() || !material.isItem()) {
                getLogger().warning("There is no item called " + name + ", see the config.yml.");
            } else {
                materials.add(material);
            }
        }
        pool.clear();
        pool.addAll(materials);
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::checkInventories, 20, 20);
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top != null && top.getHolder() instanceof CardMenu) {
                player.closeInventory();
            }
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

    BingoCard getCard() {
        return card;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can see the card.");
            } else if (card == null) {
                player.sendMessage(ChatColor.RED + "There is no bingo right now.");
            } else {
                showCard(player);
            }
            return true;
        }
        boolean start = args[0].equalsIgnoreCase("start");
        if (args.length != 1 || !start && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        if (!sender.hasPermission("bingo.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == (card != null)) {
            sender.sendMessage(ChatColor.RED + (start ? "There already is a round." : "There is no bingo right now."));
        } else if (!start) {
            card = null;
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The bingo was stopped.");
        } else if (pool.size() < BingoCard.SIZE) {
            sender.sendMessage(ChatColor.RED + "The config.yml needs at least " + BingoCard.SIZE + " items.");
        } else {
            start();
        }
        return true;
    }

    private void start() {
        List<Material> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled);
        card = new BingoCard(List.copyOf(shuffled.subList(0, BingoCard.SIZE)));
        found.clear();
        owned.clear();
        for (Player player : Bukkit.getOnlinePlayers()) {
            Set<Material> before = EnumSet.noneOf(Material.class);
            card.items().stream().filter(player.getInventory()::contains).forEach(before::add);
            owned.put(player.getUniqueId(), before);
        }
        Bukkit.broadcastMessage(ChatColor.GOLD + "Bingo! Collect three items in a row, a column or a diagonal. "
                + "See the card with /bingo.");
    }

    private void checkInventories() {
        if (card == null) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            Set<Material> own = found.computeIfAbsent(player.getUniqueId(), id -> EnumSet.noneOf(Material.class));
            Set<Material> before = owned.computeIfAbsent(player.getUniqueId(),
                    id -> EnumSet.noneOf(Material.class));
            before.removeIf(item -> !player.getInventory().contains(item));
            for (Material item : card.items()) {
                if (!own.contains(item) && !before.contains(item) && player.getInventory().contains(item)) {
                    own.add(item);
                    player.sendMessage(ChatColor.GREEN + "Found: " + nameOf(item) + " (" + own.size() + " of "
                            + BingoCard.SIZE + ")");
                }
            }
            if (card.isWon(own)) {
                win(player);
                return;
            }
        }
    }

    private void win(Player player) {
        card = null;
        Bukkit.broadcastMessage(ChatColor.GOLD + "Bingo! " + player.getName() + " won!");
        for (ItemStack rest : player.getInventory().addItem(reward.clone()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    private void showCard(Player player) {
        CardMenu menu = new CardMenu();
        menu.inventory = Bukkit.createInventory(menu, 27, "Bingo");
        Set<Material> own = found.getOrDefault(player.getUniqueId(), Set.of());
        for (int i = 0; i < BingoCard.SIZE; i++) {
            Material material = card.items().get(i);
            boolean done = own.contains(material);
            ItemStack icon = new ItemStack(done ? Material.LIME_STAINED_GLASS_PANE : material);
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName((done ? ChatColor.GREEN + "Found: " : ChatColor.WHITE + "") + nameOf(material));
            icon.setItemMeta(meta);
            menu.inventory.setItem(SLOTS[i], icon);
        }
        player.openInventory(menu.inventory);
    }

    private static String nameOf(Material material) {
        return material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof CardMenu) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof CardMenu) {
            event.setCancelled(true);
        }
    }
}
