package com.leontab.customenchants;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class CustomEnchantsPlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> SMELTED = new EnumMap<>(Map.of(
            Material.RAW_IRON, Material.IRON_INGOT,
            Material.RAW_GOLD, Material.GOLD_INGOT,
            Material.RAW_COPPER, Material.COPPER_INGOT,
            Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP,
            Material.COBBLESTONE, Material.STONE,
            Material.COBBLED_DEEPSLATE, Material.DEEPSLATE,
            Material.SAND, Material.GLASS,
            Material.RED_SAND, Material.GLASS,
            Material.CLAY_BALL, Material.BRICK));
    private static final double VENOM_CHANCE = 0.2;

    private final Map<CustomEnchant, Integer> costs = new EnumMap<>(CustomEnchant.class);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (CustomEnchant enchant : CustomEnchant.values()) {
            costs.put(enchant, Math.max(0, getConfig().getInt("costs." + enchant.key())));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private NamespacedKey keyOf(CustomEnchant enchant) {
        return new NamespacedKey(this, enchant.key());
    }

    boolean has(ItemStack item, CustomEnchant enchant) {
        return item != null && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(keyOf(enchant), PersistentDataType.BYTE);
    }

    void add(ItemStack item, CustomEnchant enchant) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(keyOf(enchant), PersistentDataType.BYTE, (byte) 1);
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add(ChatColor.GRAY + enchant.title);
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            for (CustomEnchant enchant : CustomEnchant.values()) {
                if (costs.get(enchant) > 0) {
                    sender.sendMessage(ChatColor.LIGHT_PURPLE + enchant.title + ChatColor.GRAY + ": "
                            + enchant.description + " (" + costs.get(enchant) + " levels)");
                }
            }
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can enchant items.");
            return true;
        }
        CustomEnchant enchant = CustomEnchant.find(args[0]);
        if (enchant == null || costs.get(enchant) == 0) {
            player.sendMessage(ChatColor.RED + "There is no enchantment called " + args[0] + ".");
            return true;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        int cost = costs.get(enchant);
        if (!enchant.fits(item.getType())) {
            player.sendMessage(ChatColor.RED + enchant.title + " does not fit on this item.");
        } else if (has(item, enchant)) {
            player.sendMessage(ChatColor.RED + "This item already has " + enchant.title + ".");
        } else if (player.getLevel() < cost) {
            player.sendMessage(ChatColor.RED + "You need " + cost + " levels.");
        } else {
            player.setLevel(player.getLevel() - cost);
            add(item, enchant);
            player.getInventory().setItemInMainHand(item);
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Your item now has " + enchant.title + ".");
        }
        return true;
    }

    // Runs late, so that other plugins can change the drops first
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent event) {
        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        // The items of a broken chest also count as drops, but must not be smelted
        boolean smelt = has(tool, CustomEnchant.SMELTING) && !(event.getBlockState() instanceof Container);
        boolean collect = has(tool, CustomEnchant.TELEKINESIS);
        Iterator<Item> drops = event.getItems().iterator();
        while (drops.hasNext()) {
            Item drop = drops.next();
            ItemStack item = drop.getItemStack();
            if (smelt && SMELTED.containsKey(item.getType())) {
                item = new ItemStack(SMELTED.get(item.getType()), item.getAmount());
                drop.setItemStack(item);
            }
            if (collect) {
                Map<Integer, ItemStack> rest = event.getPlayer().getInventory().addItem(item.clone());
                if (rest.isEmpty()) {
                    drops.remove(); // Removed items never appear in the world
                } else {
                    drop.setItemStack(rest.values().iterator().next());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player && event.getEntity() instanceof LivingEntity victim
                && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && has(player.getInventory().getItemInMainHand(), CustomEnchant.VENOM)
                && ThreadLocalRandom.current().nextDouble() < VENOM_CHANCE) {
            victim.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null || killer.isDead()
                || !has(killer.getInventory().getItemInMainHand(), CustomEnchant.VAMPIRE)) {
            return;
        }
        double max = killer.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        killer.setHealth(Math.min(max, killer.getHealth() + 2));
    }
}
