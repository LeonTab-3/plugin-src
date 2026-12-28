package com.leontab.trade;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TradePlugin extends JavaPlugin implements Listener {

    private static final int MAX_DISTANCE = 20;
    private static final long REQUEST_MILLIS = 60_000;
    // Protects against changing the items just before the other player clicks
    private static final long AGREE_DELAY_MILLIS = 2_000;

    private record Request(UUID target, long time) {
    }

    // Who asked whom
    private final Map<UUID, Request> requests = new HashMap<>();
    private final Set<TradeSession> sessions = new HashSet<>();
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    // The server stops this plugin before it closes the inventories, so give the items back here
    @Override
    public void onDisable() {
        List.copyOf(sessions).forEach(session -> finish(session, false));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can trade.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        if (other == null || other.equals(player) || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + "No other player called " + args[0] + " is online.");
        } else if (!isNear(player, other)) {
            player.sendMessage(ChatColor.RED + other.getName() + " is too far away.");
        } else if (hasAsked(other, player)) {
            if (isTrading(other)) {
                player.sendMessage(ChatColor.RED + other.getName() + " is trading with somebody else.");
                return true;
            }
            requests.remove(other.getUniqueId());
            requests.remove(player.getUniqueId());
            open(other, player);
        } else {
            requests.put(player.getUniqueId(), new Request(other.getUniqueId(), clock.millis()));
            player.sendMessage(ChatColor.YELLOW + "You asked " + other.getName() + " to trade.");
            other.sendMessage(ChatColor.YELLOW + player.getName() + " wants to trade. Accept with /trade "
                    + player.getName() + ".");
        }
        return true;
    }

    private static boolean isNear(Player player, Player other) {
        return player.getWorld().equals(other.getWorld())
                && player.getLocation().distance(other.getLocation()) <= MAX_DISTANCE;
    }

    private boolean hasAsked(Player asker, Player target) {
        Request request = requests.get(asker.getUniqueId());
        return request != null && request.target().equals(target.getUniqueId())
                && clock.millis() - request.time() <= REQUEST_MILLIS;
    }

    private boolean isTrading(Player player) {
        return sessions.stream()
                .anyMatch(session -> session.getFirst().equals(player) || session.getSecond().equals(player));
    }

    private void open(Player first, Player second) {
        // Closes an old window first, so that its items are given back before the new trade
        first.closeInventory();
        second.closeInventory();
        TradeSession session = new TradeSession(first, second);
        sessions.add(session);
        first.openInventory(session.getInventory());
        second.openInventory(session.getInventory());
    }

    private void finish(TradeSession session, boolean swap) {
        // Must come first, because closing the windows calls onClose below
        if (!session.end(swap)) {
            return;
        }
        sessions.remove(session);
        for (Player player : new Player[]{session.getFirst(), session.getSecond()}) {
            if (session.getInventory().equals(player.getOpenInventory().getTopInventory())) {
                player.closeInventory();
            }
            player.sendMessage(swap ? ChatColor.GREEN + "The trade is done." : ChatColor.RED + "The trade was cancelled.");
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof TradeSession session)
                || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        // These two can move items to or from the side of the other player
        if (event.isShiftClick() || event.getAction() == InventoryAction.COLLECT_TO_CURSOR
                || event.getClick() == ClickType.DOUBLE_CLICK) {
            event.setCancelled(true);
            return;
        }
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= session.getInventory().getSize()) {
            return; // The player's own inventory
        }
        if (session.isOwnSlot(player, slot)) {
            session.itemsChanged(clock.millis());
            return;
        }
        event.setCancelled(true);
        if (session.isOwnButton(player, slot)) {
            agree(session, player);
        }
    }

    private void agree(TradeSession session, Player player) {
        if (session.millisSinceChange(clock.millis()) < AGREE_DELAY_MILLIS) {
            player.sendMessage(ChatColor.RED + "The items just changed. Look at them first.");
            return;
        }
        session.toggleReady(player);
        if (session.isAgreed()) {
            // One tick later, because a window must not be closed during a click
            getServer().getScheduler().runTask(this, () -> {
                if (session.isAgreed()) {
                    finish(session, true);
                }
            });
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof TradeSession session)
                || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        List<Integer> topSlots = new ArrayList<>(event.getRawSlots());
        topSlots.removeIf(slot -> slot >= session.getInventory().getSize());
        if (!topSlots.stream().allMatch(slot -> session.isOwnSlot(player, slot))) {
            event.setCancelled(true);
        } else if (!topSlots.isEmpty()) {
            session.itemsChanged(clock.millis());
        }
    }

    // Also called when a player dies or leaves
    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof TradeSession session && sessions.contains(session)) {
            // One player closes, so the other window has to close too
            Player closing = (Player) event.getPlayer();
            Player other = closing.equals(session.getFirst()) ? session.getSecond() : session.getFirst();
            session.end(false);
            sessions.remove(session);
            closing.sendMessage(ChatColor.RED + "The trade was cancelled.");
            other.sendMessage(ChatColor.RED + "The trade was cancelled.");
            if (session.getInventory().equals(other.getOpenInventory().getTopInventory())) {
                getServer().getScheduler().runTask(this, () -> other.closeInventory());
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        requests.remove(event.getPlayer().getUniqueId());
    }
}
