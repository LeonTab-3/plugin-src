package com.leontab.auctionhouse;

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
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;

public class AuctionHousePlugin extends JavaPlugin implements Listener {

    // All items of this price still fit into an inventory
    private static final int MAX_PRICE = 1000;

    private final Map<Integer, Offer> offers = new TreeMap<>();
    // What players earned while they were offline
    private final Map<UUID, Integer> unpaid = new HashMap<>();
    private Material currency;
    private int maxOffers;
    private int nextId;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxOffers = Math.max(1, getConfig().getInt("max-offers", 5));
        String name = getConfig().getString("currency", "DIAMOND");
        currency = Material.matchMaterial(name);
        if (currency == null || !currency.isItem() || currency.isAir()) {
            getLogger().warning("Unknown currency " + name + " in the config.yml, using DIAMOND.");
            currency = Material.DIAMOND;
        }
        dataFile = new File(getDataFolder(), "offers.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (openMenu(player) != null) {
                player.closeInventory();
            }
        }
    }

    List<Offer> getOffers() {
        return new ArrayList<>(offers.values());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use the auction house.");
            return true;
        }
        if (args.length == 0) {
            AuctionMenu menu = new AuctionMenu(player.getUniqueId(), currencyName());
            menu.show(getOffers());
            player.openInventory(menu.getInventory());
            return true;
        }
        if (args.length != 2 || !args[0].equalsIgnoreCase("sell")) {
            return false;
        }
        int price;
        try {
            price = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            price = 0;
        }
        if (price < 1 || price > MAX_PRICE) {
            player.sendMessage(ChatColor.RED + "The price must be a number between 1 and " + MAX_PRICE + ".");
            return true;
        }
        sell(player, price);
        return true;
    }

    private void sell(Player player, int price) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the item that you want to sell.");
            return;
        }
        if (offers.values().stream().filter(offer -> offer.seller().equals(player.getUniqueId())).count() >= maxOffers) {
            player.sendMessage(ChatColor.RED + "You can have " + maxOffers + " offers at the same time.");
            return;
        }
        Offer offer = new Offer(nextId++, player.getUniqueId(), player.getName(), item.clone(), price);
        player.getInventory().setItemInMainHand(null);
        offers.put(offer.id(), offer);
        save();
        refreshMenus();
        player.sendMessage(ChatColor.GREEN + "Your item is in the auction house for " + price + "x "
                + currencyName() + ".");
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof AuctionMenu menu)) {
            return;
        }
        event.setCancelled(true);
        // Two fast clicks are reported as two clicks and a double click, which would buy the next offer as well
        if (!(event.getWhoClicked() instanceof Player player) || event.getClick() == ClickType.DOUBLE_CLICK) {
            return;
        }
        // Slots of the player's own inventory have higher numbers than those of the menu
        int slot = event.getRawSlot();
        if (slot == AuctionMenu.PREVIOUS_SLOT || slot == AuctionMenu.NEXT_SLOT) {
            menu.turnPage(slot == AuctionMenu.NEXT_SLOT ? 1 : -1);
            menu.show(getOffers());
            return;
        }
        Offer offer = menu.getOffer(slot);
        if (offer != null) {
            take(player, offer);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof AuctionMenu) {
            event.setCancelled(true);
        }
    }

    private void take(Player player, Offer offer) {
        // Somebody else may have been faster
        if (!offers.containsKey(offer.id())) {
            player.sendMessage(ChatColor.RED + "This item is already gone.");
            return;
        }
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(ChatColor.RED + "Your inventory is full.");
            return;
        }
        boolean own = offer.seller().equals(player.getUniqueId());
        if (!own) {
            if (!player.getInventory().containsAtLeast(new ItemStack(currency), offer.price())) {
                player.sendMessage(ChatColor.RED + "You need " + offer.price() + "x " + currencyName() + ".");
                return;
            }
            player.getInventory().removeItem(new ItemStack(currency, offer.price()));
        }
        offers.remove(offer.id());
        player.getInventory().addItem(offer.item().clone());

        Player seller = Bukkit.getPlayer(offer.seller());
        if (!own && seller == null) {
            unpaid.merge(offer.seller(), offer.price(), Integer::sum);
        }
        save();
        refreshMenus();
        if (own) {
            player.sendMessage(ChatColor.GREEN + "You took your item back.");
            return;
        }
        player.sendMessage(ChatColor.GREEN + "You bought it for " + offer.price() + "x " + currencyName() + ".");
        if (seller != null) {
            pay(seller, offer.price());
        }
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
        player.sendMessage(ChatColor.GOLD + "You sold something in the auction house and got " + amount + "x "
                + currencyName() + ".");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Integer amount = unpaid.remove(event.getPlayer().getUniqueId());
        if (amount != null) {
            save();
            pay(event.getPlayer(), amount);
        }
    }

    /** Returns the menu that the player is looking at, or null. */
    private static AuctionMenu openMenu(Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        return top != null && top.getHolder() instanceof AuctionMenu menu ? menu : null;
    }

    private void refreshMenus() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            AuctionMenu menu = openMenu(player);
            if (menu != null) {
                menu.show(getOffers());
            }
        }
    }

    private String currencyName() {
        return currency.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private void load() {
        offers.clear();
        unpaid.clear();
        YamlConfiguration data = read(dataFile);
        nextId = data.getInt("next-id", 1);
        ConfigurationSection offerData = data.getConfigurationSection("offers");
        if (offerData != null) {
            for (String id : offerData.getKeys(false)) {
                ConfigurationSection entry = offerData.getConfigurationSection(id);
                if (entry.getItemStack("item") == null) {
                    // For example an item from a newer Minecraft version
                    getLogger().warning("Offer " + id + " in " + dataFile + " cannot be read and was left out.");
                    continue;
                }
                offers.put(Integer.parseInt(id), new Offer(Integer.parseInt(id),
                        UUID.fromString(entry.getString("seller")), entry.getString("seller-name"),
                        entry.getItemStack("item"), entry.getInt("price")));
            }
        }
        ConfigurationSection unpaidData = data.getConfigurationSection("unpaid");
        if (unpaidData != null) {
            for (String id : unpaidData.getKeys(false)) {
                unpaid.put(UUID.fromString(id), unpaidData.getInt(id));
            }
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        data.set("next-id", nextId);
        for (Offer offer : offers.values()) {
            String path = "offers." + offer.id() + ".";
            data.set(path + "seller", offer.seller().toString());
            data.set(path + "seller-name", offer.sellerName());
            data.set(path + "item", offer.item());
            data.set(path + "price", offer.price());
        }
        unpaid.forEach((id, amount) -> data.set("unpaid." + id, amount));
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
