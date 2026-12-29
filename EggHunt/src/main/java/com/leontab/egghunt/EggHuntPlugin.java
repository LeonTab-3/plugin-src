package com.leontab.egghunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.TurtleEgg;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class EggHuntPlugin extends JavaPlugin implements Listener {

    private static final int MAX_EGGS = 100;
    private static final int TRIES = 20;

    private final Random random = new Random();
    private final Set<Block> eggs = new HashSet<>();
    private final Map<UUID, Integer> found = new LinkedHashMap<>();
    private int radius;
    private int normalEggs;
    private int seconds;
    private ItemStack reward;
    private int secondsLeft;
    private BossBar bar;
    private BukkitTask task; // null = no hunt

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(5, Math.min(100, getConfig().getInt("radius", 40)));
        normalEggs = Math.max(1, Math.min(MAX_EGGS, getConfig().getInt("eggs", 10)));
        seconds = Math.max(10, getConfig().getInt("seconds", 300));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        stop();
    }

    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 3.");
        return new ItemStack(Material.DIAMOND, 3);
    }

    Set<Block> getEggs() {
        return eggs;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            if (task == null) {
                sender.sendMessage(ChatColor.RED + "There is no egg hunt.");
            } else {
                stop();
                Bukkit.broadcastMessage(ChatColor.YELLOW + "The egg hunt was stopped.");
            }
            return true;
        }
        if (args.length < 1 || args.length > 2 || !args[0].equalsIgnoreCase("start")) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can start an egg hunt, because the eggs are hidden around them.");
            return true;
        }
        int amount = normalEggs;
        if (args.length == 2) {
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        if (amount < 1 || amount > MAX_EGGS) {
            player.sendMessage(ChatColor.RED + "There can be 1 to " + MAX_EGGS + " eggs.");
        } else if (task != null) {
            player.sendMessage(ChatColor.RED + "There already is an egg hunt.");
        } else {
            start(player, amount);
        }
        return true;
    }

    private void start(Player player, int amount) {
        for (int i = 0; i < amount; i++) {
            hideEgg(player.getLocation());
        }
        if (eggs.isEmpty()) {
            player.sendMessage(ChatColor.RED + "There is no good place for eggs here.");
            return;
        }
        secondsLeft = seconds;
        bar = Bukkit.createBossBar("", BarColor.YELLOW, BarStyle.SOLID);
        Bukkit.getOnlinePlayers().forEach(bar::addPlayer);
        updateBar();
        Bukkit.broadcastMessage(ChatColor.YELLOW + player.getName() + " hid " + eggs.size()
                + (eggs.size() == 1 ? " egg" : " eggs") + " around X " + player.getLocation().getBlockX() + ", Z "
                + player.getLocation().getBlockZ() + ". Click them to collect them!");
        task = getServer().getScheduler().runTaskTimer(this, this::countDown, 20, 20);
    }

    private void hideEgg(Location middle) {
        for (int i = 0; i < TRIES; i++) {
            int x = middle.getBlockX() + random.nextInt(2 * radius + 1) - radius;
            int z = middle.getBlockZ() + random.nextInt(2 * radius + 1) - radius;
            Block ground = middle.getWorld().getHighestBlockAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            Block place = ground.getRelative(BlockFace.UP);
            if (!ground.getType().isSolid() || !place.getType().isAir()
                    || place.getY() >= middle.getWorld().getMaxHeight()) {
                continue;
            }
            place.setType(Material.TURTLE_EGG);
            if (place.getBlockData() instanceof TurtleEgg data) {
                data.setEggs(1 + random.nextInt(data.getMaximumEggs()));
                place.setBlockData(data);
            }
            eggs.add(place);
            return;
        }
    }

    private void updateBar() {
        bar.setTitle(eggs.size() + (eggs.size() == 1 ? " egg" : " eggs") + " left, " + secondsLeft + "s");
        bar.setProgress((double) secondsLeft / seconds);
    }

    private void countDown() {
        secondsLeft--;
        // Something else could have removed them, for example a piston
        eggs.removeIf(egg -> egg.getType() != Material.TURTLE_EGG);
        if (secondsLeft <= 0 || eggs.isEmpty()) {
            finish();
        } else {
            updateBar();
        }
    }

    private void collect(Player player, Block egg) {
        eggs.remove(egg);
        egg.setType(Material.AIR);
        int now = found.merge(player.getUniqueId(), 1, Integer::sum);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        player.sendMessage(ChatColor.YELLOW + "You have " + now + (now == 1 ? " egg." : " eggs."));
        if (eggs.isEmpty()) {
            finish();
        } else {
            updateBar();
        }
    }

    private void finish() {
        Map<UUID, Integer> result = new LinkedHashMap<>(found);
        stop();
        if (result.isEmpty()) {
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The egg hunt is over. Nobody found an egg.");
            return;
        }
        int best = Collections.max(result.values());
        // With the same number of eggs everybody wins
        List<UUID> winners = result.keySet().stream().filter(id -> result.get(id) == best).toList();
        Bukkit.broadcastMessage(ChatColor.YELLOW
                + String.join(", ", winners.stream().map(id -> Bukkit.getOfflinePlayer(id).getName()).toList())
                + " won the egg hunt with " + best + (best == 1 ? " egg!" : " eggs!"));
        for (UUID id : winners) {
            Player winner = Bukkit.getPlayer(id);
            if (winner == null) {
                continue;
            }
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void stop() {
        if (task == null) {
            return;
        }
        task.cancel();
        task = null;
        bar.removeAll();
        for (Block egg : eggs) {
            if (egg.getType() == Material.TURTLE_EGG) {
                egg.setType(Material.AIR);
            }
        }
        eggs.clear();
        found.clear();
    }

    // Before the plugins that protect areas, because the eggs may lie in one
    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || !eggs.contains(block)) {
            return;
        }
        event.setCancelled(true);
        // Stepping on an egg does not break it. A right-click is an event for every hand.
        if (event.getAction() != Action.PHYSICAL && event.getHand() != EquipmentSlot.OFF_HAND
                && block.getType() == Material.TURTLE_EGG) {
            collect(event.getPlayer(), block);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (eggs.contains(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    // Mobs trample eggs too
    @EventHandler(ignoreCancelled = true)
    public void onTrample(EntityInteractEvent event) {
        if (eggs.contains(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(eggs::contains);
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(eggs::contains);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (task != null) {
            bar.addPlayer(event.getPlayer());
        }
    }
}
