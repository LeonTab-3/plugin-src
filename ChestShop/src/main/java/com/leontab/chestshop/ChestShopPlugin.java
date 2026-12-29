package com.leontab.chestshop;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.block.data.type.Chest;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A shop is a chest with a wall sign on it:
 * <pre>
 * [Shop]
 * 16 DIRT      (what the buyer gets)
 * 1 DIAMOND    (what the buyer pays)
 * </pre>
 */
public class ChestShopPlugin extends JavaPlugin implements Listener {

    private static final String TITLE = "[Shop]";
    private static final BlockFace[] SIDES = {BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST};

    private NamespacedKey ownerKey; // On the sign: who owns the shop. On a chest: who placed it.

    @Override
    public void onEnable() {
        ownerKey = new NamespacedKey(this, "owner");
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Remembered, so that nobody can turn the chest of somebody else into a shop
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlaceChest(BlockPlaceEvent event) {
        if (event.getBlockPlaced().getType() == Material.CHEST) {
            writeOwner(event.getBlockPlaced(), event.getPlayer());
        }
    }

    private void writeOwner(Block block, Player owner) {
        if (block.getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, owner.getUniqueId().toString());
            state.update();
        }
    }

    private boolean isOwner(Block block, Player player) {
        return block.getState() instanceof TileState state && player.getUniqueId().toString()
                .equals(state.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCreate(SignChangeEvent event) {
        String title = event.getLine(0);
        if (title == null || !ChatColor.stripColor(title).trim().equalsIgnoreCase(TITLE)) {
            return;
        }
        Player player = event.getPlayer();
        Block sign = event.getBlock();
        try {
            checkPlace(sign, player);
            Offer offer = Offer.parse(event.getLine(1), event.getLine(2));
            event.setLine(0, ChatColor.DARK_BLUE + TITLE);
            event.setLine(1, describe(offer.goods()));
            event.setLine(2, describe(offer.price()));
            event.setLine(3, player.getName());
        } catch (IllegalArgumentException e) {
            event.setLine(0, ChatColor.DARK_RED + "[Error]");
            player.sendMessage(ChatColor.RED + e.getMessage());
            return;
        }
        // One tick later, because the server writes the text of the sign after this event
        getServer().getScheduler().runTask(this, () -> writeOwner(sign, player));
        player.sendMessage(ChatColor.GREEN + "Your shop is open. Put the items into the chest.");
    }

    private void checkPlace(Block sign, Player player) {
        Block chest = chestBehind(sign);
        if (chest == null) {
            throw new IllegalArgumentException("Put the sign on the side of a chest.");
        }
        for (Block half : halvesOf(chest)) {
            if (!isOwner(half, player)) {
                throw new IllegalArgumentException("This is not your chest. If it is older than this plugin, "
                        + "break it and place it again.");
            }
        }
        if (findShopSign(chest) != null) {
            throw new IllegalArgumentException("This chest already is a shop.");
        }
    }

    // Written so that Offer can read it again
    private static String describe(ItemStack item) {
        return item.getAmount() + " " + item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    /** Returns the chest that a wall sign hangs on, or null. */
    private static Block chestBehind(Block sign) {
        if (!Tag.WALL_SIGNS.isTagged(sign.getType()) || !(sign.getBlockData() instanceof WallSign data)) {
            return null;
        }
        Block behind = sign.getRelative(data.getFacing().getOppositeFace());
        return behind.getType() == Material.CHEST ? behind : null;
    }

    /** Both blocks of a double chest, or just the one block. */
    private static List<Block> halvesOf(Block chest) {
        List<Block> halves = new ArrayList<>(List.of(chest));
        if (chest.getBlockData() instanceof Chest data && data.getType() != Chest.Type.SINGLE) {
            BlockFace right = switch (data.getFacing()) {
                case NORTH -> BlockFace.EAST;
                case EAST -> BlockFace.SOUTH;
                case SOUTH -> BlockFace.WEST;
                default -> BlockFace.NORTH;
            };
            halves.add(chest.getRelative(data.getType() == Chest.Type.LEFT ? right : right.getOppositeFace()));
        }
        return halves;
    }

    private boolean isShopSign(Block block) {
        return chestBehind(block) != null && block.getState() instanceof TileState state
                && state.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
    }

    /** Returns the sign of the shop that this block belongs to, or null. */
    Block findShopSign(Block block) {
        if (isShopSign(block)) {
            return block;
        }
        if (block.getType() != Material.CHEST) {
            return null;
        }
        for (Block half : halvesOf(block)) {
            for (BlockFace side : SIDES) {
                Block sign = half.getRelative(side);
                if (isShopSign(sign) && half.equals(chestBehind(sign))) {
                    return sign;
                }
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Block clicked = event.getClickedBlock();
        Block sign = findShopSign(clicked);
        if (sign == null) {
            return;
        }
        Player player = event.getPlayer();
        if (clicked.equals(sign)) {
            event.setCancelled(true); // Otherwise the sign could be edited
            if (isOwner(sign, player)) {
                player.sendMessage(ChatColor.YELLOW + "This is your own shop.");
            } else {
                buy(player, sign);
            }
        } else if (!isOwner(sign, player) && !player.hasPermission("chestshop.admin")) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "This is a shop. Right-click the sign to buy.");
        }
    }

    private void buy(Player buyer, Block signBlock) {
        Sign sign = (Sign) signBlock.getState();
        Offer offer;
        try {
            offer = Offer.parse(sign.getLine(1), sign.getLine(2));
        } catch (IllegalArgumentException e) {
            buyer.sendMessage(ChatColor.RED + "This shop is broken.");
            return;
        }
        Inventory stock = ((Container) chestBehind(signBlock).getState()).getInventory();
        Inventory own = buyer.getInventory();

        // Everything is checked before anything moves, so that no items get lost halfway
        if (!own.containsAtLeast(offer.price(), offer.price().getAmount())) {
            buyer.sendMessage(ChatColor.RED + "You need " + describe(offer.price()) + ".");
        } else if (!stock.containsAtLeast(offer.goods(), offer.goods().getAmount())) {
            buyer.sendMessage(ChatColor.RED + "This shop is sold out.");
        } else if (!hasRoom(stock, offer.price())) {
            buyer.sendMessage(ChatColor.RED + "The chest of this shop is full.");
        } else if (!hasRoom(own, offer.goods())) {
            buyer.sendMessage(ChatColor.RED + "Your inventory is full.");
        } else {
            own.removeItem(offer.price().clone());
            stock.removeItem(offer.goods().clone());
            own.addItem(offer.goods().clone());
            stock.addItem(offer.price().clone());
            buyer.sendMessage(ChatColor.GREEN + "You bought " + describe(offer.goods()) + " for "
                    + describe(offer.price()) + ".");
        }
    }

    private static boolean hasRoom(Inventory inventory, ItemStack item) {
        int room = 0;
        for (ItemStack slot : inventory.getStorageContents()) {
            if (slot == null || slot.getType().isAir()) {
                room += item.getMaxStackSize();
            } else if (slot.isSimilar(item)) {
                room += Math.max(0, item.getMaxStackSize() - slot.getAmount());
            }
        }
        return room >= item.getAmount();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block sign = findShopSign(event.getBlock());
        if (sign != null && !isOwner(sign, event.getPlayer()) && !event.getPlayer().hasPermission("chestshop.admin")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "This shop belongs to somebody else.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> findShopSign(block) != null);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> findShopSign(block) != null);
    }

    // A hopper below the chest would empty the shop
    @EventHandler(ignoreCancelled = true)
    public void onHopper(InventoryMoveItemEvent event) {
        Location location = event.getSource().getLocation();
        if (location != null && location.getBlock().getType() == Material.CHEST
                && findShopSign(location.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    // A piston breaks the sign of a shop, and a wither breaks any block
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPiston(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(block -> findShopSign(block) != null)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPiston(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(block -> findShopSign(block) != null)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (findShopSign(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }
}
