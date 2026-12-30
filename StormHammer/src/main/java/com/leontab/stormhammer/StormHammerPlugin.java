package com.leontab.stormhammer;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class StormHammerPlugin extends JavaPlugin implements Listener {

    private SpecialItem hammer;
    private Cooldown cooldown;
    private int range;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("wait-seconds", 6));
        range = Math.max(5, Math.min(100, getConfig().getInt("range", 40)));
        hammer = new SpecialItem(this, "stormhammer", Material.IRON_AXE, "Storm hammer", "Right-click: lightning")
                .craftedFrom(1, "III", " L ", " S ", Map.of('I', Material.IRON_BLOCK, 'L', Material.LIGHTNING_ROD, 'S',
                        Material.STICK));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return hammer.give(sender, args);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!hammer.is(event.getItem()) || event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        event.setCancelled(true);
        Block target = event.getClickedBlock() != null ? event.getClickedBlock() : player.getTargetBlockExact(range);
        if (target == null) {
            player.sendMessage(ChatColor.RED + "Look at a block that is closer.");
        } else if (cooldown.use(player)) {
            player.getWorld().strikeLightning(target.getLocation().add(0.5, 1, 0.5))
                    .getPersistentDataContainer().set(new NamespacedKey(this, "owner"), PersistentDataType.STRING,
                    player.getUniqueId().toString());
        }
    }

    /** The owner is not hurt by the own lightning. */
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        String owner = event.getDamager().getPersistentDataContainer().get(new NamespacedKey(this, "owner"),
                PersistentDataType.STRING);
        if (event.getEntity().getUniqueId().toString().equals(owner)) {
            event.setCancelled(true);
        }
    }
}
