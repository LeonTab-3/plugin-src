package com.leontab.chestlock;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChestLockPlugin extends JavaPlugin implements Listener {

    /** What happens with the next chest a player clicks. The friend is only used for /chesttrust. */
    private record Order(String command, UUID friend, String friendName) {
    }

    private final Map<UUID, Order> orders = new HashMap<>();
    private NamespacedKey ownerKey;
    private NamespacedKey friendsKey; // UUIDs with commas between them

    @Override
    public void onEnable() {
        ownerKey = new NamespacedKey(this, "owner");
        friendsKey = new NamespacedKey(this, "friends");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can lock chests.");
            return true;
        }
        Player friend = null;
        if (command.getName().equals("chesttrust")) {
            if (args.length != 1) {
                return false;
            }
            friend = Bukkit.getPlayerExact(args[0]);
            if (friend == null || !player.canSee(friend) || friend.equals(player)) {
                player.sendMessage(ChatColor.RED + args[0] + (player.equals(friend) ? " is you." : " is not online."));
                return true;
            }
        }
        orders.put(player.getUniqueId(), new Order(command.getName(), friend == null ? null : friend.getUniqueId(),
                friend == null ? null : friend.getName()));
        player.sendMessage(ChatColor.YELLOW + "Now click a chest, a barrel or a shulker box.");
        return true;
    }

    /** Both halves of a double chest, one container, or nothing if this is something else. */
    private static List<Container> containersOf(InventoryHolder holder) {
        List<Container> containers = new ArrayList<>();
        if (holder instanceof DoubleChest chest) {
            if (chest.getLeftSide() instanceof Container left) {
                containers.add(left);
            }
            if (chest.getRightSide() instanceof Container right) {
                containers.add(right);
            }
        } else if (holder instanceof Container container && isLockable(container.getInventory().getType())) {
            containers.add(container);
        }
        return containers;
    }

    private static List<Container> containersOf(Block block) {
        BlockState state = block.getState();
        return state instanceof Container container && isLockable(container.getInventory().getType())
                ? containersOf(container.getInventory().getHolder()) : List.of();
    }

    private static boolean isLockable(InventoryType type) {
        return type == InventoryType.CHEST || type == InventoryType.BARREL || type == InventoryType.SHULKER_BOX;
    }

    private String ownerOf(List<Container> containers) {
        for (Container container : containers) {
            String owner = container.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
            if (owner != null) {
                return owner;
            }
        }
        return null;
    }

    private List<String> friendsOf(List<Container> containers) {
        for (Container container : containers) {
            String friends = container.getPersistentDataContainer().get(friendsKey, PersistentDataType.STRING);
            if (friends != null) {
                return new ArrayList<>(List.of(friends.split(",")));
            }
        }
        return new ArrayList<>();
    }

    private boolean isOwner(Player player, String owner) {
        return owner == null || owner.equals(player.getUniqueId().toString())
                || player.hasPermission("chestlock.bypass");
    }

    boolean isLocked(Block block) {
        return ownerOf(containersOf(block)) != null;
    }

    private void store(List<Container> containers, String owner, List<String> friends) {
        for (Container container : containers) {
            PersistentDataContainer data = container.getPersistentDataContainer();
            if (owner == null) {
                data.remove(ownerKey);
            } else {
                data.set(ownerKey, PersistentDataType.STRING, owner);
            }
            if (friends.isEmpty()) {
                data.remove(friendsKey);
            } else {
                data.set(friendsKey, PersistentDataType.STRING, String.join(",", friends));
            }
            container.update();
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.useInteractedBlock() == Event.Result.DENY) {
            return; // Another plugin protects this place
        }
        Player player = event.getPlayer();
        List<Container> containers = containersOf(block);
        if (containers.isEmpty()) {
            return;
        }
        String owner = ownerOf(containers);
        Order order = orders.remove(player.getUniqueId());
        if (order != null) {
            event.setCancelled(true);
            carryOut(player, order, containers, owner);
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK && !isOwner(player, owner)
                && !friendsOf(containers).contains(player.getUniqueId().toString())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "This is locked.");
        }
    }

    private void carryOut(Player player, Order order, List<Container> containers, String owner) {
        if (!isOwner(player, owner)) {
            player.sendMessage(ChatColor.RED + "This belongs to somebody else.");
            return;
        }
        if (order.command().equals("lock")) {
            if (owner != null) {
                player.sendMessage(ChatColor.RED + "This is already locked.");
                return;
            }
            store(containers, player.getUniqueId().toString(), List.of());
            player.sendMessage(ChatColor.GREEN + "Locked. Only you can open it. Let friends in with /chesttrust.");
        } else if (owner == null) {
            player.sendMessage(ChatColor.RED + "This is not locked.");
        } else if (order.command().equals("unlock")) {
            store(containers, null, List.of());
            player.sendMessage(ChatColor.YELLOW + "Unlocked. Everyone can open it.");
        } else {
            List<String> friends = friendsOf(containers);
            String friend = order.friend().toString();
            boolean added = !friends.remove(friend) && friends.add(friend);
            store(containers, owner, friends);
            player.sendMessage(added ? ChatColor.GREEN + order.friendName() + " can open it now."
                    : ChatColor.YELLOW + order.friendName() + " can no longer open it.");
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!isOwner(event.getPlayer(), ownerOf(containersOf(event.getBlock())))) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "This is locked.");
        }
    }

    // Hoppers would be a way around the lock
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHopper(InventoryMoveItemEvent event) {
        Inventory source = event.getSource();
        if (isLockable(source.getType()) && ownerOf(containersOf(source.getHolder())) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onExplosion(EntityExplodeEvent event) {
        event.blockList().removeIf(this::isLocked);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onExplosion(BlockExplodeEvent event) {
        event.blockList().removeIf(this::isLocked);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBurn(BlockBurnEvent event) {
        if (isLocked(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        orders.remove(event.getPlayer().getUniqueId());
    }

    // A piston breaks shulker boxes, and a wither breaks any block
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPiston(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(this::isLocked)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPiston(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(this::isLocked)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (isLocked(event.getBlock())) {
            event.setCancelled(true);
        }
    }
}
