package com.leontab.petrevive;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class PetRevivePlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "pet");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Tameable pet) || !pet.isTamed() || pet.getOwner() == null
                || pet instanceof AbstractHorse) {
            return;
        }
        String name = pet.getCustomName() == null ? "" : pet.getCustomName();
        String type = pet.getType().name().toLowerCase(Locale.ROOT);
        String look = pet instanceof Wolf wolf ? wolf.getCollarColor().name()
                : pet instanceof Cat cat ? cat.getCatType().name() + "," + cat.getCollarColor().name()
                : pet instanceof Parrot parrot ? parrot.getVariant().name() : "";
        ItemStack collar = Items.named(Material.LEAD, ChatColor.AQUA + "Collar of " + (name.isEmpty() ? "a " + type
                : name),
                ChatColor.GRAY + "Hold a golden apple in the other hand", ChatColor.GRAY + "and click the ground");
        ItemMeta meta = collar.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING,
                pet.getType().name() + ";" + look + ";" + name);
        collar.setItemMeta(meta);
        Player owner = getServer().getPlayer(pet.getOwner().getUniqueId());
        if (owner != null) {
            Items.give(owner, collar);
            owner.sendMessage(ChatColor.AQUA + "Your friend is dead, but you have the collar. It is not the end.");
        } else {
            event.getDrops().add(collar);
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        ItemStack collar = event.getItem();
        String data = event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || collar == null || !collar.hasItemMeta() ? null
                : collar.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (data == null) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        ItemStack apple = player.getInventory().getItemInOffHand();
        if (apple.getType() != Material.GOLDEN_APPLE) {
            player.sendMessage(ChatColor.RED + "Hold a golden apple in your other hand.");
            return;
        }
        String[] parts = data.split(";", 3);
        Location place = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation();
        Entity entity = player.getWorld().spawnEntity(new Location(place.getWorld(), place.getX() + 0.5, place.getY(),
                place.getZ() + 0.5), EntityType.valueOf(parts[0]));
        if (!(entity instanceof Tameable pet)) {
            entity.remove();
            return;
        }
        pet.setOwner(player);
        pet.setTamed(true);
        if (!parts[2].isEmpty()) {
            pet.setCustomName(parts[2]);
        }
        look(pet, parts[1]);
        player.getInventory().setItemInMainHand(null);
        ItemStack rest = apple.clone();
        rest.setAmount(apple.getAmount() - 1);
        player.getInventory().setItemInOffHand(rest.getAmount() > 0 ? rest : null);
        player.sendMessage(ChatColor.GREEN + "Welcome back!");
        player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.5f, 1.3f);
    }

    private static void look(Tameable pet, String look) {
        if (pet instanceof Wolf wolf) {
            wolf.setCollarColor(DyeColor.valueOf(look));
        } else if (pet instanceof Cat cat) {
            cat.setCatType(Cat.Type.valueOf(look.split(",")[0]));
            cat.setCollarColor(DyeColor.valueOf(look.split(",")[1]));
        } else if (pet instanceof Parrot parrot) {
            parrot.setVariant(Parrot.Variant.valueOf(look));
        }
    }
}
