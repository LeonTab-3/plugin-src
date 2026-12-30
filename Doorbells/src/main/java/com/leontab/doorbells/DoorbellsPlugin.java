package com.leontab.doorbells;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DoorbellsPlugin extends JavaPlugin implements Listener {

    private static final List<BlockFace> SIDES = List.of(BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH,
            BlockFace.EAST, BlockFace.WEST);

    private NamespacedKey key;
    private final Map<Block, Long> rung = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "owner");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSign(SignChangeEvent event) {
        if (!"[bell]".equalsIgnoreCase(ChatColor.stripColor(event.getLine(0)))) {
            return;
        }
        event.setLine(0, ChatColor.DARK_BLUE + "[Bell]");
        event.setLine(1, event.getPlayer().getName());
        // The text is only there after this event
        getServer().getScheduler().runTask(this, () -> {
            if (event.getBlock().getState() instanceof Sign sign) {
                sign.getPersistentDataContainer().set(key, PersistentDataType.STRING,
                        event.getPlayer().getUniqueId().toString());
                sign.update();
            }
        });
        event.getPlayer().sendMessage(ChatColor.GREEN + "Your doorbell is ready. Put a button next to the sign.");
    }

    private UUID owner(Block button) {
        for (BlockFace side : SIDES) {
            if (button.getRelative(side).getState() instanceof Sign sign) {
                String id = sign.getPersistentDataContainer().get(key, PersistentDataType.STRING);
                if (id != null) {
                    return UUID.fromString(id);
                }
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPress(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getHand() == EquipmentSlot.HAND
                && event.useInteractedBlock() != Event.Result.DENY
                && event.getClickedBlock().getType().name().endsWith("_BUTTON")) {
            UUID owner = owner(event.getClickedBlock());
            if (owner != null) {
                ring(event.getPlayer(), event.getClickedBlock(), owner, System.currentTimeMillis());
            }
        }
    }

    void ring(Player guest, Block button, UUID id, long now) {
        long pause = Math.max(0, getConfig().getInt("seconds", 5)) * 1000L;
        rung.values().removeIf(time -> now - time >= pause);
        if (pause > 0 && rung.putIfAbsent(button, now) != null) {
            return;
        }
        button.getWorld().playSound(button.getLocation(), Sound.BLOCK_BELL_USE, 1, 1.5f);
        Player owner = getServer().getPlayer(id);
        if (owner == null) {
            guest.sendMessage(ChatColor.YELLOW + "Nobody is at home.");
        } else if (!owner.equals(guest)) {
            guest.sendMessage(ChatColor.GREEN + "Ding dong!");
            owner.sendMessage(ChatColor.GOLD + guest.getName() + " rings at your door (" + button.getX() + " "
                    + button.getY() + " " + button.getZ() + ").");
            owner.playSound(owner.getLocation(), Sound.BLOCK_BELL_USE, 1, 1.5f);
        }
    }
}
