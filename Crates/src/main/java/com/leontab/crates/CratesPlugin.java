package com.leontab.crates;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

public class CratesPlugin extends JavaPlugin implements Listener {

    private static final Set<Material> BLOCKS = Set.of(Material.CHEST, Material.ENDER_CHEST, Material.BARREL);
    private static final String REMOVE = ""; // No crate can have this name

    private final Random random = new Random();
    private final Map<String, List<Prize>> crates = new TreeMap<>();
    private final Map<UUID, String> orders = new HashMap<>(); // What happens with the next chest a player clicks
    private NamespacedKey crateKey; // On chests and on keys: the name of the crate

    @Override
    public void onEnable() {
        saveDefaultConfig();
        crateKey = new NamespacedKey(this, "crate");
        ConfigurationSection section = getConfig().getConfigurationSection("crates");
        for (String name : section == null ? Set.<String>of() : section.getKeys(false)) {
            List<Prize> prizes = new ArrayList<>();
            for (String line : section.getStringList(name)) {
                Prize prize = Prize.parse(line);
                if (prize == null) {
                    getLogger().warning("The prize \"" + line + "\" of the crate " + name + " is wrong.");
                } else {
                    prizes.add(prize);
                }
            }
            if (prizes.isEmpty() || !name.matches("[a-z0-9_-]+")) {
                getLogger().warning("The crate " + name + " in the config.yml does not work. It needs a name in small "
                        + "letters and at least one prize.");
            } else {
                crates.put(name, prizes);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    ItemStack createKey(String crate, int amount) {
        ItemStack key = new ItemStack(Material.TRIPWIRE_HOOK, amount);
        ItemMeta meta = key.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Key for a " + crate + " crate");
        meta.setLore(List.of(ChatColor.GRAY + "Click the crate with it"));
        meta.getPersistentDataContainer().set(crateKey, PersistentDataType.STRING, crate);
        key.setItemMeta(meta);
        return key;
    }

    /** Returns the crate that a key opens, or null for other items. */
    private String crateOf(ItemStack item) {
        return item == null || item.getType() != Material.TRIPWIRE_HOOK || !item.hasItemMeta() ? null
                : item.getItemMeta().getPersistentDataContainer().get(crateKey, PersistentDataType.STRING);
    }

    /** Returns the name of the crate, or null for other blocks. */
    String crateOf(Block block) {
        return BLOCKS.contains(block.getType()) && block.getState() instanceof TileState state
                ? state.getPersistentDataContainer().get(crateKey, PersistentDataType.STRING) : null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("key") && (args.length == 3 || args.length == 4)) {
            return giveKeys(sender, args);
        }
        boolean set = action.equals("set") && args.length == 2;
        if (!set && !(action.equals("remove") && args.length == 1)) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can click a chest.");
        } else if (set && !crates.containsKey(args[1].toLowerCase(Locale.ROOT))) {
            tellUnknown(sender, args[1]);
        } else {
            orders.put(player.getUniqueId(), set ? args[1].toLowerCase(Locale.ROOT) : REMOVE);
            player.sendMessage(ChatColor.YELLOW + "Now click a chest, an ender chest or a barrel.");
        }
        return true;
    }

    private void tellUnknown(CommandSender sender, String crate) {
        sender.sendMessage(ChatColor.RED + "There is no crate called " + crate + ". Crates: "
                + String.join(", ", crates.keySet()));
    }

    private boolean giveKeys(CommandSender sender, String[] args) {
        Player target = Bukkit.getPlayerExact(args[1]);
        String crate = args[2].toLowerCase(Locale.ROOT);
        int amount;
        try {
            amount = args.length == 4 ? Integer.parseInt(args[3]) : 1;
        } catch (NumberFormatException e) {
            return false;
        }
        if (target == null) {
            sender.sendMessage(ChatColor.RED + args[1] + " is not online.");
        } else if (!crates.containsKey(crate)) {
            tellUnknown(sender, args[2]);
        } else if (amount < 1 || amount > 64) {
            sender.sendMessage(ChatColor.RED + "The amount must be between 1 and 64.");
        } else {
            give(target, createKey(crate, amount));
            target.sendMessage(ChatColor.GOLD + "You got " + amount + (amount == 1 ? " key" : " keys") + " for a "
                    + crate + " crate!");
            sender.sendMessage(ChatColor.GREEN + target.getName() + " got " + amount + "x " + crate + ".");
        }
        return true;
    }

    private static void give(Player player, ItemStack item) {
        for (ItemStack rest : player.getInventory().addItem(item).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || !BLOCKS.contains(block.getType())) {
            return;
        }
        Player player = event.getPlayer();
        String order = orders.remove(player.getUniqueId());
        if (order != null) {
            event.setCancelled(true);
            carryOut(player, block, order);
            return;
        }
        String crate = event.getAction() == Action.RIGHT_CLICK_BLOCK ? crateOf(block) : null;
        if (crate == null) {
            return;
        }
        event.setCancelled(true);
        // The game reports a click once for every hand
        if (event.getHand() == EquipmentSlot.HAND) {
            open(player, crate);
        }
    }

    private void carryOut(Player player, Block block, String order) {
        TileState state = (TileState) block.getState();
        if (order.equals(REMOVE)) {
            state.getPersistentDataContainer().remove(crateKey);
        } else {
            state.getPersistentDataContainer().set(crateKey, PersistentDataType.STRING, order);
        }
        state.update();
        player.sendMessage(ChatColor.GREEN + (order.equals(REMOVE) ? "This is no crate anymore."
                : "This is a " + order + " crate now."));
    }

    private void open(Player player, String crate) {
        List<Prize> prizes = crates.get(crate);
        if (prizes == null) {
            player.sendMessage(ChatColor.RED + "This crate does not work anymore. Please tell an admin.");
            return;
        }
        ItemStack key = player.getInventory().getItemInMainHand();
        if (!crate.equals(crateOf(key))) {
            int sum = Prize.sumOf(prizes);
            player.sendMessage(ChatColor.GOLD + "You need a key for this " + crate + " crate. Inside can be:");
            for (Prize prize : prizes) {
                player.sendMessage(ChatColor.YELLOW + "" + prize + ChatColor.GRAY + " ("
                        + Math.round(1000.0 * prize.weight() / sum) / 10.0 + "%)");
            }
            return;
        }
        key.setAmount(key.getAmount() - 1);
        player.getInventory().setItemInMainHand(key.getAmount() == 0 ? null : key);
        Prize prize = Prize.pick(prizes, random.nextInt(Prize.sumOf(prizes)));
        give(player, prize.item().clone());
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " won " + prize + " from a " + crate + " crate!");
    }

    // A placed key would become a normal tripwire hook
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (crateOf(event.getItemInHand()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (crateOf(event.getBlock()) != null) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "This is a crate."
                    + (event.getPlayer().hasPermission("crates.manage") ? " Use /crate remove first." : ""));
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> crateOf(block) != null);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> crateOf(block) != null);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        orders.remove(event.getPlayer().getUniqueId());
    }
}
