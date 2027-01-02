package com.leontab.shopkeepers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ShopKeepersPlugin extends JavaPlugin implements Listener {

    private static final double NEAR = 6;
    static final int MOST = 128; // A trade has room for two stacks

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "shop");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isShop(Entity entity) {
        return entity.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    static MerchantRecipe trade(ItemStack goods, int price) {
        MerchantRecipe trade = new MerchantRecipe(goods.clone(), 0, 1_000_000_000, false);
        trade.addIngredient(new ItemStack(Material.DIAMOND, Math.min(64, price)));
        if (price > 64) {
            trade.addIngredient(new ItemStack(Material.DIAMOND, price - 64));
        }
        return trade;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can do this.");
            return true;
        }
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("create") && args.length > 1) {
            create(player, String.join(" ", List.of(args).subList(1, args.length)));
            return true;
        }
        boolean isAdd = action.equals("add") && args.length == 2 && args[1].matches("\\d{1,3}");
        if (!isAdd && (args.length != 1 || !action.matches("clear|remove"))) {
            return false;
        }
        Villager shop = closest(player);
        if (shop == null) {
            player.sendMessage(ChatColor.RED + "There is no shopkeeper near you.");
        } else if (isAdd) {
            add(player, shop, Integer.parseInt(args[1]));
        } else if (action.equals("clear")) {
            shop.setRecipes(List.of());
            player.sendMessage(ChatColor.YELLOW + "The shop is empty now.");
        } else {
            shop.remove();
            player.sendMessage(ChatColor.YELLOW + "The shopkeeper went home.");
        }
        return true;
    }

    private void create(Player player, String name) {
        Villager shop = player.getWorld().spawn(player.getLocation(), Villager.class, villager -> {
            villager.setAI(false);
            villager.setInvulnerable(true);
            villager.setSilent(true);
            villager.setRemoveWhenFarAway(false);
            villager.setCustomName(ChatColor.translateAlternateColorCodes('&', name));
            villager.setCustomNameVisible(true);
            villager.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        });
        shop.setRecipes(List.of());
        player.sendMessage(ChatColor.GREEN + "Here is the shop. Hold something and use /shopkeeper add <price>.");
    }

    private Villager closest(Player player) {
        return player.getNearbyEntities(NEAR, NEAR, NEAR).stream()
                .filter(entity -> entity instanceof Villager && isShop(entity)).map(Villager.class::cast)
                .min(Comparator.comparingDouble(shop -> shop.getLocation().distanceSquared(player.getLocation())))
                .orElse(null);
    }

    private void add(Player player, Villager shop, int price) {
        ItemStack goods = player.getInventory().getItemInMainHand();
        if (goods.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold what the shop should sell.");
        } else if (price < 1 || price > MOST) {
            player.sendMessage(ChatColor.RED + "The price has to be between 1 and " + MOST + " diamonds.");
        } else {
            List<MerchantRecipe> trades = new ArrayList<>(shop.getRecipes());
            trades.add(trade(goods, price));
            shop.setRecipes(trades);
            player.sendMessage(ChatColor.GREEN + "The shop sells this for " + price + " diamonds now.");
        }
    }

    /** Lightning would make a witch out of it. */
    @EventHandler(ignoreCancelled = true)
    public void onChange(EntityTransformEvent event) {
        if (isShop(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    /** Creative players can hurt everything. */
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (isShop(event.getEntity()) && event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
        }
    }
}
