package com.leontab.wands;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.time.Clock;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class WandsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey wandKey; // On a wand: which one it is. On a snowball: that it came from a wand.
    private final Map<Wand, Integer> cooldownSeconds = new EnumMap<>(Wand.class);
    private final Map<UUID, Map<Wand, Long>> readyAt = new HashMap<>();
    private int blinkDistance;
    private double frostDamage;
    private double healingAmount;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        wandKey = new NamespacedKey(this, "wand");
        for (Wand wand : Wand.values()) {
            cooldownSeconds.put(wand, Math.max(0, getConfig().getInt("cooldowns." + wand.key(), 10)));
            ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(this, wand.key()), createItem(wand));
            recipe.shape("C", "R", "R");
            recipe.setIngredient('C', wand.core);
            recipe.setIngredient('R', Material.BLAZE_ROD);
            getServer().addRecipe(recipe);
        }
        blinkDistance = Math.max(1, Math.min(50, getConfig().getInt("blink-distance", 8)));
        frostDamage = Math.max(0, getConfig().getDouble("frost-damage", 4));
        healingAmount = Math.max(0, getConfig().getDouble("healing-amount", 6));
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Otherwise a /reload would try to add the recipes a second time
    @Override
    public void onDisable() {
        for (Wand wand : Wand.values()) {
            getServer().removeRecipe(new NamespacedKey(this, wand.key()));
        }
    }

    ItemStack createItem(Wand wand) {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + wand.title);
        meta.setLore(List.of(ChatColor.GRAY + wand.description, ChatColor.GRAY + "Right-click to use"));
        meta.getPersistentDataContainer().set(wandKey, PersistentDataType.STRING, wand.name());
        item.setItemMeta(meta);
        return item;
    }

    private Wand wandOf(ItemStack item) {
        if (item == null || item.getType() != Material.BLAZE_ROD || !item.hasItemMeta()) {
            return null;
        }
        String name = item.getItemMeta().getPersistentDataContainer().get(wandKey, PersistentDataType.STRING);
        for (Wand wand : Wand.values()) {
            if (wand.name().equals(name)) {
                return wand;
            }
        }
        return null;
    }

    // A wand still is a blaze rod, so without this it could be turned into blaze powder by accident
    @EventHandler
    public void onCraft(PrepareItemCraftEvent event) {
        for (ItemStack item : event.getInventory().getMatrix()) {
            if (wandOf(item) != null) {
                event.getInventory().setResult(null);
                return;
            }
        }
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Wand wand = wandOf(event.getItem());
        if (wand == null || event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        // Doors and chests still open with a wand in the hand
        if (event.getClickedBlock() != null && event.getClickedBlock().getType().isInteractable()
                && !event.getPlayer().isSneaking()) {
            return;
        }
        Player player = event.getPlayer();
        Map<Wand, Long> ready = readyAt.computeIfAbsent(player.getUniqueId(), id -> new EnumMap<>(Wand.class));
        long left = ready.getOrDefault(wand, 0L) - clock.millis();
        if (left > 0) {
            player.sendMessage(ChatColor.RED + "Your wand needs " + (left + 999) / 1000 + " more seconds.");
            return;
        }
        boolean used = switch (wand) {
            case BLINK -> blink(player);
            case FROST -> shoot(player);
            case HEALING -> heal(player);
        };
        if (used) {
            ready.put(wand, clock.millis() + cooldownSeconds.get(wand) * 1000L);
        }
    }

    // Goes forward step by step and stops in front of the first wall
    private boolean blink(Player player) {
        Location goal = player.getLocation();
        Vector step = goal.getDirection().multiply(0.5);
        boolean moved = false;
        for (int i = 0; i < blinkDistance * 2; i++) {
            Location next = goal.clone().add(step);
            if (!hasRoom(next)) {
                break;
            }
            goal = next;
            moved = true;
        }
        if (!moved) {
            player.sendMessage(ChatColor.RED + "There is no room.");
            return false;
        }
        if (!player.teleport(goal)) {
            return false;
        }
        player.setFallDistance(0);
        player.getWorld().playSound(goal, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1);
        return true;
    }

    private static boolean hasRoom(Location feet) {
        // The body is 0.6 wide, so the corners could be inside a wall while the middle is not
        for (double x : new double[]{-0.3, 0.3}) {
            for (double z : new double[]{-0.3, 0.3}) {
                Block block = feet.clone().add(x, 0, z).getBlock();
                if (block.getType().isSolid() || block.getRelative(0, 1, 0).getType().isSolid()
                        || feet.clone().add(x, 1.8, z).getBlock().getType().isSolid()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean shoot(Player player) {
        Snowball ball = player.launchProjectile(Snowball.class);
        ball.getPersistentDataContainer().set(wandKey, PersistentDataType.STRING, Wand.FROST.name());
        return true;
    }

    private boolean heal(Player player) {
        double max = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        if (player.getHealth() >= max) {
            player.sendMessage(ChatColor.RED + "You are not hurt.");
            return false;
        }
        player.setHealth(Math.min(max, player.getHealth() + healingAmount));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 2);
        return true;
    }

    // A normal snowball does no damage. Set early, so that other plugins can still forbid the hit.
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onSnowHits(EntityDamageByEntityEvent event) {
        if (isWandSnow(event)) {
            event.setDamage(frostDamage);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSnowHasHit(EntityDamageByEntityEvent event) {
        if (isWandSnow(event) && event.getEntity() instanceof LivingEntity victim) {
            victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, 1));
        }
    }

    private boolean isWandSnow(EntityDamageByEntityEvent event) {
        return event.getDamager() instanceof Snowball
                && event.getDamager().getPersistentDataContainer().has(wandKey, PersistentDataType.STRING);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // A cooldown that is still running stays, so rejoining does not help
        Map<Wand, Long> ready = readyAt.get(event.getPlayer().getUniqueId());
        if (ready != null && ready.values().stream().allMatch(time -> time <= clock.millis())) {
            readyAt.remove(event.getPlayer().getUniqueId());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        for (Wand wand : Wand.values()) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + wand.title + ChatColor.GRAY + ": " + wand.description
                    + ". Craft: " + wand.core.name().toLowerCase(Locale.ROOT).replace('_', ' ')
                    + " above two blaze rods.");
        }
        return true;
    }
}
