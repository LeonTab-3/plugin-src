package com.leontab.glider;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class GliderPlugin extends JavaPlugin implements Listener {

    private static final int CHECK_TICKS = 4;
    private static final double OPENS_AFTER = 2; // Blocks, so it does not open with every jump

    private final Set<UUID> gliding = new HashSet<>();
    private NamespacedKey key;
    private double speed;
    private double sink;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        speed = Math.max(0, Math.min(2, getConfig().getDouble("speed", 0.6)));
        // Players who do not sink at all are kicked for flying
        sink = Math.max(0.05, Math.min(1, getConfig().getDouble("sink", 0.2)));
        key = new NamespacedKey(this, "glider");
        ShapedRecipe recipe = new ShapedRecipe(key, createGlider());
        recipe.shape("LLL", "SFS");
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('F', Material.FEATHER);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::check),
                CHECK_TICKS, CHECK_TICKS);
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(key);
    }

    ItemStack createGlider() {
        // An item that nothing is made of
        ItemStack glider = new ItemStack(Material.WARPED_FUNGUS_ON_A_STICK);
        ItemMeta meta = glider.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Glider");
        meta.setLore(List.of(ChatColor.GRAY + "Hold it while you fall"));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        glider.setItemMeta(meta);
        return glider;
    }

    private boolean isGlider(ItemStack item) {
        return item.getType() == Material.WARPED_FUNGUS_ON_A_STICK
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Glider: " + ChatColor.YELLOW + "craft it from three leather above a "
                + "stick, a feather and another stick. Hold it in your hand and jump from somewhere high.");
        return true;
    }

    private void check(Player player) {
        boolean holding = isGlider(player.getInventory().getItemInMainHand())
                || isGlider(player.getInventory().getItemInOffHand());
        if (!holding || player.isDead() || player.isFlying() || player.isGliding() || player.isInsideVehicle()
                || !player.hasPermission("glider.use") || player.isOnGround() || player.isInWater()) {
            gliding.remove(player.getUniqueId());
            return;
        }
        if (!gliding.contains(player.getUniqueId())) {
            if (player.getFallDistance() < OPENS_AFTER) {
                return;
            }
            gliding.add(player.getUniqueId());
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 1, 1);
        }
        Vector direction = player.getLocation().getDirection().setY(0);
        // Straight up or down there is no forward
        if (direction.lengthSquared() > 0.0001) {
            direction.normalize().multiply(speed);
        }
        // The effect makes the flight smooth between two pushes, and nobody gets hurt at the end
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 3 * CHECK_TICKS, 0, true, false,
                false));
        player.setVelocity(direction.setY(-sink));
        player.setFallDistance(0);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        gliding.remove(event.getPlayer().getUniqueId());
    }
}
