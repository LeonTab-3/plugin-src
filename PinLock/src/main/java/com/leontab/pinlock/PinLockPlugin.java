package com.leontab.pinlock;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.spec.KeySpec;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** The PIN is typed in a menu, because commands are written into the log of the server. */
public class PinLockPlugin extends JavaPlugin implements Listener {

    private static final int LENGTH = 4;
    private static final int MAX_TRIES = 3;
    private static final int ROUNDS = 60_000;
    // The slots of the digits 0 to 9, like on a phone
    private static final int[] SLOTS = {40, 12, 13, 14, 21, 22, 23, 30, 31, 32};

    private static class Pad implements InventoryHolder {
        private final Inventory inventory;
        private final boolean choosing;
        private String typed = "";

        private Pad(boolean choosing) {
            this.choosing = choosing;
            inventory = Bukkit.createInventory(this, 45, choosing ? "Choose a PIN" : "Enter your PIN");
            for (int digit = 0; digit < SLOTS.length; digit++) {
                inventory.setItem(SLOTS[digit], Items.named(Material.WHITE_CONCRETE, ChatColor.WHITE + "" + digit));
            }
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private final Set<UUID> locked = new HashSet<>();
    private final Map<UUID, Integer> tries = new HashMap<>();
    private DataFile data; // "<uuid>.salt" and "<uuid>.hash"

    @Override
    public void onEnable() {
        data = new DataFile(this, "pins.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean isLocked(Player player) {
        return locked.contains(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a PIN.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("set")) {
            player.openInventory(new Pad(true).getInventory());
        } else if (args[0].equalsIgnoreCase("remove")) {
            data.yaml.set(player.getUniqueId().toString(), null);
            data.save();
            player.sendMessage(ChatColor.YELLOW + "Your account has no PIN anymore.");
        } else {
            return false;
        }
        return true;
    }

    static String hash(String pin, String salt) {
        try {
            KeySpec spec = new PBEKeySpec(pin.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), ROUNDS, 256);
            return HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e); // Every Java has it
        }
    }

    private void finish(Player player, Pad pad) {
        String id = player.getUniqueId().toString();
        if (pad.choosing) {
            String salt = UUID.randomUUID().toString();
            data.yaml.set(id + ".salt", salt);
            data.yaml.set(id + ".hash", hash(pad.typed, salt));
            data.save();
            player.closeInventory();
            player.sendMessage(ChatColor.GREEN + "Your PIN is saved. You need it every time you join.");
        } else if (hash(pad.typed, data.yaml.getString(id + ".salt", "")).equals(data.yaml.getString(id + ".hash"))) {
            locked.remove(player.getUniqueId());
            tries.remove(player.getUniqueId());
            player.closeInventory();
            player.sendMessage(ChatColor.GREEN + "Welcome back!");
        } else if (tries.merge(player.getUniqueId(), 1, Integer::sum) >= MAX_TRIES) {
            tries.remove(player.getUniqueId());
            player.kickPlayer("Wrong PIN.");
        } else {
            pad.typed = "";
            player.sendMessage(ChatColor.RED + "Wrong PIN. Try again.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (data.yaml.contains(player.getUniqueId() + ".hash")) {
            locked.add(player.getUniqueId());
            getServer().getScheduler().runTaskLater(this, () -> askAgain(player), 20);
        }
    }

    private void askAgain(Player player) {
        if (player.isOnline() && isLocked(player)) {
            player.openInventory(new Pad(false).getInventory());
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)
                || !(event.getView().getTopInventory().getHolder() instanceof Pad pad)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClick() == ClickType.DOUBLE_CLICK) {
            return; // Two fast clicks are reported as two clicks and a double click, but the digit counts only twice
        }
        for (int digit = 0; digit < SLOTS.length; digit++) {
            // A fifth digit in the same moment would save a PIN that nobody can type again
            if (event.getRawSlot() == SLOTS[digit] && pad.typed.length() < LENGTH) {
                pad.typed += digit;
                if (pad.typed.length() == LENGTH) {
                    // Menus must not be closed inside a click
                    getServer().getScheduler().runTask(this, () -> finish(player, pad));
                }
                return;
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Pad) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player && isLocked(player)) {
            getServer().getScheduler().runTaskLater(this, () -> askAgain(player), 5);
        }
    }

    // Without the PIN nothing works
    @EventHandler(priority = EventPriority.LOWEST)
    public void onMove(PlayerMoveEvent event) {
        if (isLocked(event.getPlayer()) && event.getTo() != null
                && event.getFrom().distanceSquared(event.getTo()) > 0) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        event.setCancelled(event.isCancelled() || isLocked(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        event.setCancelled(event.isCancelled() || isLocked(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDrop(PlayerDropItemEvent event) {
        event.setCancelled(event.isCancelled() || isLocked(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (isLocked(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onClickEntity(PlayerInteractEntityEvent event) {
        if (isLocked(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && isLocked(player)
                || event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player attacker
                && isLocked(attacker)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        locked.remove(event.getPlayer().getUniqueId());
    }
}
