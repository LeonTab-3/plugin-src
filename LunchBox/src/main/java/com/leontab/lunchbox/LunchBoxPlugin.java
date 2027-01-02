package com.leontab.lunchbox;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public class LunchBoxPlugin extends JavaPlugin implements Listener {

    private static class Box implements InventoryHolder {

        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private static final Map<Material, Integer> FOOD = Map.ofEntries(Map.entry(Material.COOKED_BEEF, 8),
            Map.entry(Material.COOKED_PORKCHOP, 8), Map.entry(Material.COOKED_MUTTON, 6),
            Map.entry(Material.COOKED_CHICKEN, 6), Map.entry(Material.COOKED_SALMON, 6), Map.entry(Material.COOKED_COD,
            5),
            Map.entry(Material.COOKED_RABBIT, 5), Map.entry(Material.BREAD, 5), Map.entry(Material.BAKED_POTATO, 5),
            Map.entry(Material.PUMPKIN_PIE, 8), Map.entry(Material.GOLDEN_CARROT, 6), Map.entry(Material.APPLE, 4),
            Map.entry(Material.CARROT, 3), Map.entry(Material.MELON_SLICE, 2), Map.entry(Material.SWEET_BERRIES, 2),
            Map.entry(Material.COOKIE, 2));

    private SpecialItem box;

    @Override
    public void onEnable() {
        box = new SpecialItem(this, "lunchbox", Material.IRON_NUGGET, "Lunch box", "Right-click to fill it")
                .craftedFrom(1, "LIL", "LBL", "LLL", Map.of('L', Material.LEATHER, 'I', Material.IRON_INGOT, 'B',
                        Material.BOWL));
        new RightClick(this, box, 0, this::open);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return box.give(sender, args);
    }

    private NamespacedKey key(Material food) {
        return new NamespacedKey(this, food.name().toLowerCase(Locale.ROOT));
    }

    // Every box belongs to its player, so all boxes of one player have the same content
    private int count(Player player, Material food) {
        return player.getPersistentDataContainer().getOrDefault(key(food), PersistentDataType.INTEGER, 0);
    }

    private void setCount(Player player, Material food, int count) {
        if (count > 0) {
            player.getPersistentDataContainer().set(key(food), PersistentDataType.INTEGER, count);
        } else {
            player.getPersistentDataContainer().remove(key(food));
        }
    }

    private void open(Player player) {
        Box holder = new Box();
        holder.inventory = getServer().createInventory(holder, 18, "Lunch box");
        for (Material food : FOOD.keySet()) {
            for (int left = count(player, food); left > 0; left -= 64) {
                holder.inventory.addItem(new ItemStack(food, Math.min(64, left)));
            }
            setCount(player, food, 0); // It is in the menu now
        }
        player.openInventory(holder.inventory);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof Box) || !(event.getPlayer() instanceof Player player)) {
            return;
        }
        for (ItemStack item : event.getInventory().getContents()) {
            if (item == null || item.getType().isAir()) {
                continue;
            }
            if (FOOD.containsKey(item.getType()) && item.isSimilar(new ItemStack(item.getType()))) {
                setCount(player, item.getType(), count(player, item.getType()) + item.getAmount());
            } else {
                // Everything else goes back
                for (ItemStack rest : player.getInventory().addItem(item).values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), rest);
                }
            }
        }
        event.getInventory().clear();
    }

    /** The food of an open box would be lost, because a stopped plugin does not hear that it is closed. */
    @EventHandler
    public void onDisable(PluginDisableEvent event) {
        if (event.getPlugin().equals(this)) {
            for (Player player : List.copyOf(getServer().getOnlinePlayers())) {
                Inventory open = player.getOpenInventory().getTopInventory();
                if (open != null && open.getHolder() instanceof Box) {
                    player.closeInventory();
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHungry(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getFoodLevel() >= 20
                || Stream.of(player.getInventory().getContents()).noneMatch(box::is)) {
            return;
        }
        int missing = 20 - event.getFoodLevel();
        for (Map.Entry<Material, Integer> food : FOOD.entrySet()) {
            int count = count(player, food.getKey());
            // Nothing is wasted
            if (count > 0 && food.getValue() <= missing) {
                setCount(player, food.getKey(), count - 1);
                getServer().getScheduler().runTask(this, () -> {
                    player.setFoodLevel(Math.min(20, player.getFoodLevel() + food.getValue()));
                    player.setSaturation(Math.min(player.getFoodLevel(), player.getSaturation() + food.getValue()));
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 0.5f, 1);
                });
                return;
            }
        }
    }
}
