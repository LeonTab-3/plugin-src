package com.leontab.killeffects;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class KillEffectsPlugin extends JavaPlugin implements Listener {

    static final List<String> NAMES = List.of("None", "Lightning", "Flames", "Smoke", "Gold rain", "Scream", "Shatter");
    private static final List<Material> ICONS = List.of(Material.BARRIER, Material.LIGHTNING_ROD, Material.BLAZE_POWDER,
            Material.CAMPFIRE, Material.GOLD_NUGGET, Material.GHAST_TEAR, Material.GLASS);

    private class Picker extends Menu {

        Picker() {
            super(1, "Kill effects");
            for (int i = 0; i < NAMES.size(); i++) {
                set(i, ICONS.get(i), NAMES.get(i));
            }
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            if (slot < NAMES.size()) {
                player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, slot);
                player.sendMessage(ChatColor.GREEN + "Your effect: " + NAMES.get(slot));
                // Menus must not be closed inside a click
                getServer().getScheduler().runTask(KillEffectsPlugin.this, () -> player.closeInventory());
            }
        }
    }

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "effect");
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Picker().open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null && !killer.equals(event.getEntity())) {
            show(event.getEntity().getLocation(),
                    killer.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0));
        }
    }

    void show(Location place, int effect) {
        World world = place.getWorld();
        switch (effect) {
            case 1 -> world.strikeLightningEffect(place);
            case 2 -> {
                for (int i = 0; i < 8; i++) {
                    world.playEffect(place.clone().add(0, i * 0.25, 0), Effect.MOBSPAWNER_FLAMES, 0);
                }
                world.playSound(place, Sound.ENTITY_BLAZE_SHOOT, 1, 0.8f);
            }
            case 3 -> {
                for (BlockFace face : BlockFace.values()) {
                    world.playEffect(place, Effect.SMOKE, face.isCartesian() ? face : BlockFace.SELF);
                }
                world.playSound(place, Sound.BLOCK_FIRE_EXTINGUISH, 1, 1);
            }
            case 4 -> goldRain(place);
            case 5 -> world.playSound(place, Sound.ENTITY_GHAST_SCREAM, 1, 0.6f);
            case 6 -> world.playEffect(place, Effect.STEP_SOUND, data(Material.GLASS));
            default -> {
                // No effect
            }
        }
    }

    /** The kind of data depends on the version of the server. */
    private static Object data(Material material) {
        return Effect.STEP_SOUND.getData() == Material.class ? material : material.createBlockData();
    }

    /** The nuggets fly around, nobody can pick them up. */
    private void goldRain(Location place) {
        List<Item> nuggets = new ArrayList<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < 20; i++) {
            ItemStack nugget = new ItemStack(Material.GOLD_NUGGET);
            ItemMeta meta = nugget.getItemMeta();
            meta.setDisplayName("Gold rain " + i); // Different names, or they become one stack
            nugget.setItemMeta(meta);
            Item item = place.getWorld().dropItem(place.clone().add(0, 1, 0), nugget);
            item.setPickupDelay(Integer.MAX_VALUE);
            item.setPersistent(false);
            item.setVelocity(new Vector(random.nextDouble(-0.3, 0.3), 0.5, random.nextDouble(-0.3, 0.3)));
            nuggets.add(item);
        }
        getServer().getScheduler().runTaskLater(this, () -> nuggets.forEach(Entity::remove), 40);
    }
}
