package com.leontab.luckyblock;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class LuckyBlockPlugin extends JavaPlugin implements Listener {

    // Looks lucky, and unlike most blocks it can store a marker that survives a restart
    static final Material BLOCK = Material.BEEHIVE;

    private final Random random = new Random();
    private final Map<Outcome, Integer> weights = new EnumMap<>(Outcome.class);
    private final List<ItemStack> loot = new ArrayList<>();
    private NamespacedKey luckyKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        luckyKey = new NamespacedKey(this, "lucky");
        for (Outcome outcome : Outcome.values()) {
            weights.put(outcome, Math.max(0, getConfig().getInt("outcomes." + outcome)));
        }
        for (String line : getConfig().getStringList("loot")) {
            try {
                loot.add(parseItem(line));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Loot \"" + line + "\" in the config.yml is wrong: " + e.getMessage());
            }
        }

        getServer().getPluginManager().registerEvents(this, this);
        if (getConfig().getBoolean("craftable", true)) {
            ShapedRecipe recipe = new ShapedRecipe(luckyKey, createItem(1));
            recipe.shape("GGG", "GDG", "GGG");
            recipe.setIngredient('G', Material.GOLD_INGOT);
            recipe.setIngredient('D', Material.DROPPER);
            getServer().addRecipe(recipe);
        }
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(luckyKey);
    }

    /** Reads an item such as "DIAMOND 2". */
    private static ItemStack parseItem(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || material.isAir() || !material.isItem()) {
            throw new IllegalArgumentException("unknown item " + parts[0]);
        }
        int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
        if (amount < 1 || amount > material.getMaxStackSize()) {
            throw new IllegalArgumentException("the amount must be between 1 and " + material.getMaxStackSize());
        }
        return new ItemStack(material, amount);
    }

    ItemStack createItem(int amount) {
        ItemStack item = new ItemStack(BLOCK, amount);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Lucky Block");
        meta.setLore(List.of(ChatColor.GRAY + "Place it, break it and see what happens"));
        meta.getPersistentDataContainer().set(luckyKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item.getType() != BLOCK || !item.hasItemMeta()
                || !item.getItemMeta().getPersistentDataContainer().has(luckyKey, PersistentDataType.BYTE)) {
            return;
        }
        if (event.getBlockPlaced().getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(luckyKey, PersistentDataType.BYTE, (byte) 1);
            state.update();
        }
    }

    boolean isLuckyBlock(Block block) {
        return block.getType() == BLOCK && block.getState() instanceof TileState state
                && state.getPersistentDataContainer().has(luckyKey, PersistentDataType.BYTE);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!isLuckyBlock(event.getBlock())) {
            return;
        }
        event.setDropItems(false);
        Outcome outcome = pickOutcome();
        if (outcome != null) {
            // One tick later, when the block is really gone
            Location center = event.getBlock().getLocation().add(0.5, 0, 0.5);
            getServer().getScheduler().runTask(this, () -> run(outcome, event.getPlayer(), center));
        }
    }

    private Outcome pickOutcome() {
        int total = weights.values().stream().mapToInt(Integer::intValue).sum();
        if (total == 0) {
            return null;
        }
        int number = random.nextInt(total);
        for (Map.Entry<Outcome, Integer> entry : weights.entrySet()) {
            number -= entry.getValue();
            if (number < 0) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("The weights do not add up");
    }

    void run(Outcome outcome, Player player, Location location) {
        World world = location.getWorld();
        switch (outcome) {
            case LOOT -> {
                if (!loot.isEmpty()) {
                    world.dropItemNaturally(location, loot.get(random.nextInt(loot.size())).clone());
                }
            }
            case BLESSING -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 20, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 120 * 20, 1));
                player.sendMessage(ChatColor.GREEN + "You feel blessed!");
            }
            case LAUNCH -> {
                player.setVelocity(new Vector(0, 2, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 20 * 20, 0));
                player.sendMessage(ChatColor.YELLOW + "Up you go!");
            }
            case ZOMBIES -> {
                for (int i = 0; i < 3; i++) {
                    world.spawn(location, Zombie.class);
                }
                player.sendMessage(ChatColor.RED + "That was not so lucky...");
            }
            case TNT -> {
                protectBlocksFrom(world.spawn(location, TNTPrimed.class));
                player.sendMessage(ChatColor.RED + "Run!");
            }
        }
    }

    void protectBlocksFrom(TNTPrimed tnt) {
        tnt.getPersistentDataContainer().set(luckyKey, PersistentDataType.BYTE, (byte) 1);
    }

    // Our TNT hurts, but it must not destroy anybody's house
    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (event.getEntity() instanceof TNTPrimed
                && event.getEntity().getPersistentDataContainer().has(luckyKey, PersistentDataType.BYTE)) {
            event.blockList().clear();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1 || args.length > 2) {
            return false;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
            return true;
        }
        int amount = 1;
        if (args.length == 2) {
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (amount < 1 || amount > 64) {
            sender.sendMessage(ChatColor.RED + "The amount must be between 1 and 64.");
            return true;
        }
        // Whatever does not fit into the inventory falls on the ground. Dead players lose what is in it.
        for (ItemStack rest : target.isDead() ? List.of(createItem(amount))
                : target.getInventory().addItem(createItem(amount)).values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), rest);
        }
        sender.sendMessage(ChatColor.GREEN + target.getName() + " got " + amount + "x Lucky Block.");
        return true;
    }
}
