package com.leontab.buildbattle;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class BuildBattlePlugin extends JavaPlugin implements Listener {

    private static final int MIN_PLAYERS = 2;
    // The first one is 1 point, the last one is 5 points
    private static final List<Material> VOTES = List.of(Material.RED_WOOL, Material.ORANGE_WOOL, Material.YELLOW_WOOL,
            Material.LIME_WOOL, Material.DIAMOND_BLOCK);
    // These could do something outside of the plot. Ice can melt to water.
    private static final Set<Material> FORBIDDEN = Set.of(Material.TNT, Material.PISTON, Material.STICKY_PISTON,
            Material.DISPENSER, Material.DROPPER, Material.SPAWNER, Material.RESPAWN_ANCHOR, Material.DRAGON_EGG,
            Material.WITHER_SKELETON_SKULL, Material.CARVED_PUMPKIN, Material.JACK_O_LANTERN,
            Material.ICE);

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private final List<Builder> builders = new ArrayList<>(); // Everybody who began, also those who left
    private NamespacedKey gameModeKey; // On players during the game: their game mode from before
    private NamespacedKey placeKey; // And where they were
    private int buildSeconds;
    private int voteSeconds;
    private int plotSize;
    private int height;
    private List<String> themes;
    private ItemStack reward;
    private String theme;
    private Builder shown; // Whose building everybody looks at. null = everybody builds
    private int secondsLeft;
    private boolean teleporting; // Only the plugin itself may teleport the players
    private BossBar bar;
    private BukkitTask task; // null = no game

    @Override
    public void onEnable() {
        saveDefaultConfig();
        gameModeKey = new NamespacedKey(this, "game_mode");
        placeKey = new NamespacedKey(this, "place");
        buildSeconds = Math.max(1, Math.min(60, getConfig().getInt("build-minutes", 5))) * 60;
        voteSeconds = Math.max(5, getConfig().getInt("vote-seconds", 15));
        plotSize = Math.max(5, Math.min(40, getConfig().getInt("plot-size", 15)));
        height = Math.max(5, Math.min(40, getConfig().getInt("height", 20)));
        themes = getConfig().getStringList("themes");
        if (themes.isEmpty()) {
            themes = List.of("House");
        }
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        getServer().getPluginManager().registerEvents(this, this);
        // One tick later, because other plugins may still load their worlds
        getServer().getScheduler().runTask(this, this::clearAfterCrash);
    }

    @Override
    public void onDisable() {
        endGame();
    }

    /** A damaged file is kept under another name, because saving would overwrite all settings in it. */
    @Override
    public void saveConfig() {
        File file = new File(getDataFolder(), "config.yml");
        try {
            if (file.exists()) {
                new YamlConfiguration().load(file);
            }
        } catch (IOException | InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                getLogger().log(Level.SEVERE, "Could not read " + file + ", so nothing was saved.", e);
                return;
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        super.saveConfig();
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
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 5.");
        return new ItemStack(Material.DIAMOND, 5);
    }

    boolean isRunning() {
        return task != null;
    }

    List<Builder> getBuilders() {
        return builders;
    }

    Builder getShown() {
        return shown;
    }

    private Location corner() {
        World world = Bukkit.getWorld(getConfig().getString("plots.world", ""));
        return world == null ? null : new Location(world, getConfig().getInt("plots.x"), getConfig().getInt("plots.y"),
                getConfig().getInt("plots.z"));
    }

    /** The number of used plots is saved during a game. It is only still there if the server crashed. */
    private void clearAfterCrash() {
        Location corner = corner();
        int count = getConfig().getInt("plots.used");
        if (corner != null && count > 0 && !isRunning()) {
            for (int i = 0; i < count; i++) {
                Plot.number(corner, i, getConfig().getInt("plots.size"), getConfig().getInt("plots.height")).clear();
            }
            saveUsedPlots(0);
        }
    }

    private void saveUsedPlots(int count) {
        getConfig().set("plots.used", count);
        getConfig().set("plots.size", plotSize);
        getConfig().set("plots.height", height);
        saveConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                joinOrLeave(player);
            } else {
                sender.sendMessage("Only players can join.");
            }
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (args.length != 1 || !action.matches("set|start|stop")) {
            return false;
        }
        if (!sender.hasPermission("buildbattle.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (action.equals("stop")) {
            if (isRunning()) {
                broadcast(ChatColor.YELLOW + "The game was stopped.");
                endGame();
            } else {
                sender.sendMessage(ChatColor.RED + "There is no game.");
            }
        } else if (isRunning()) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (action.equals("start")) {
            start(sender);
        } else if (sender instanceof Player player) {
            setPlace(player);
        } else {
            sender.sendMessage("Only players can set the plots, because they need a place.");
        }
        return true;
    }

    private void setPlace(Player player) {
        Location here = player.getLocation();
        getConfig().set("plots.world", here.getWorld().getName());
        getConfig().set("plots.x", here.getBlockX());
        getConfig().set("plots.y", here.getBlockY());
        getConfig().set("plots.z", here.getBlockZ());
        saveConfig();
        player.sendMessage(ChatColor.GREEN + "The first plot begins here, the others follow to the east. They only "
                + "exist during the game and need free air.");
    }

    private void joinOrLeave(Player player) {
        if (isRunning()) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else if (!player.getInventory().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Put all your items into a chest first.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.AQUA + player.getName() + " joined Build Battle (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /buildbattle!");
        }
    }

    private void start(CommandSender sender) {
        for (Player player : List.copyOf(joined)) {
            if (!player.getInventory().isEmpty() || player.isDead()) {
                joined.remove(player);
                player.sendMessage(ChatColor.RED + "You are not in the game, because you have items with you.");
            }
        }
        Location corner = corner();
        if (corner == null) {
            sender.sendMessage(ChatColor.RED + "Set the place of the plots first with /buildbattle set.");
            return;
        }
        if (joined.size() < MIN_PLAYERS) {
            sender.sendMessage(ChatColor.RED + "At least " + MIN_PLAYERS
                    + " players with an empty inventory have to join with /buildbattle.");
            return;
        }
        List<Plot> plots = new ArrayList<>();
        for (int i = 0; i < joined.size(); i++) {
            plots.add(Plot.number(corner, i, plotSize, height));
        }
        if (!plots.stream().allMatch(Plot::isFree)) {
            sender.sendMessage(ChatColor.RED + "There is something in the way of the plots. Choose a place with "
                    + "more free air, for example high in the sky.");
            return;
        }

        saveUsedPlots(plots.size());
        theme = themes.get(random.nextInt(themes.size()));
        shown = null;
        secondsLeft = buildSeconds;
        bar = Bukkit.createBossBar("", BarColor.BLUE, BarStyle.SOLID);
        for (int i = 0; i < plots.size(); i++) {
            Player player = joined.get(i);
            plots.get(i).prepare();
            builders.add(new Builder(player, plots.get(i)));
            player.closeInventory();
            player.leaveVehicle();
            remember(player);
            bar.addPlayer(player);
            move(player, plots.get(i).middle());
            player.setGameMode(GameMode.CREATIVE);
        }
        joined.clear();
        task = getServer().getScheduler().runTaskTimer(this, this::everySecond, 20, 20);
        broadcast(ChatColor.AQUA + "Build this: " + ChatColor.GOLD + theme + ChatColor.AQUA + "! You have "
                + buildSeconds / 60 + " minutes.");
        updateBar();
    }

    /** Written on the player, so that nobody keeps the creative mode after a crash. */
    private void remember(Player player) {
        Location place = player.getLocation();
        player.getPersistentDataContainer().set(gameModeKey, PersistentDataType.STRING, player.getGameMode().name());
        player.getPersistentDataContainer().set(placeKey, PersistentDataType.STRING, place.getWorld().getName() + ";"
                + place.getX() + ";" + place.getY() + ";" + place.getZ());
    }

    private void restore(Player player) {
        String gameMode = player.getPersistentDataContainer().get(gameModeKey, PersistentDataType.STRING);
        String place = player.getPersistentDataContainer().get(placeKey, PersistentDataType.STRING);
        if (gameMode == null || place == null) {
            return;
        }
        player.closeInventory();
        player.getInventory().clear(); // Only things from the creative mode, because it was empty before
        player.setItemOnCursor(null);
        player.setGameMode(GameMode.valueOf(gameMode));
        player.setFallDistance(0);
        String[] parts = place.split(";");
        World world = Bukkit.getWorld(parts[0]);
        move(player, world == null ? Bukkit.getWorlds().get(0).getSpawnLocation() : new Location(world,
                Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3])));
        player.getPersistentDataContainer().remove(gameModeKey);
        player.getPersistentDataContainer().remove(placeKey);
    }

    private void move(Player player, Location place) {
        teleporting = true;
        try {
            player.teleport(place);
        } finally {
            teleporting = false;
        }
    }

    private void everySecond() {
        secondsLeft--;
        if (secondsLeft <= 0) {
            showNext();
        } else {
            if (shown == null && (secondsLeft == 60 || secondsLeft == 10)) {
                broadcast(ChatColor.YELLOW + "" + secondsLeft + " seconds left!");
            }
            updateBar();
        }
    }

    private void updateBar() {
        bar.setTitle((shown == null ? "Theme: " + theme : "Building of " + shown.player.getName()) + " | "
                + secondsLeft / 60 + ":" + String.format(Locale.ROOT, "%02d", secondsLeft % 60));
        bar.setProgress(Math.max(0, Math.min(1, (double) secondsLeft / (shown == null ? buildSeconds : voteSeconds))));
    }

    private List<Builder> active() {
        return builders.stream().filter(builder -> !builder.left).toList();
    }

    /** Goes on to the next building, or ends the game after the last one. */
    private void showNext() {
        int next = shown == null ? 0 : builders.indexOf(shown) + 1;
        while (next < builders.size() && builders.get(next).left) {
            next++;
        }
        if (next == builders.size()) {
            announceWinner();
            return;
        }
        shown = builders.get(next);
        secondsLeft = voteSeconds;
        for (Builder builder : active()) {
            Player player = builder.player;
            player.closeInventory();
            player.getInventory().clear();
            if (builder != shown) {
                for (int i = 0; i < VOTES.size(); i++) {
                    player.getInventory().setItem(i, voteItem(i));
                }
            }
            move(player, shown.plot.middle().add(0, height / 2.0, 0));
            player.setAllowFlight(true);
            player.setFlying(true);
        }
        broadcast(ChatColor.AQUA + "This is the building of " + shown.player.getName()
                + ". Vote by clicking with one of the blocks.");
        updateBar();
    }

    private static ItemStack voteItem(int index) {
        ItemStack item = new ItemStack(VOTES.get(index));
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "" + (index + 1) + (index == 0 ? " point" : " points"));
        item.setItemMeta(meta);
        return item;
    }

    private void announceWinner() {
        List<Builder> ranking = active().stream().sorted(Comparator.comparingInt(Builder::points).reversed()).toList();
        int most = ranking.get(0).points();
        // Several players can have the same number of points
        List<Player> winners = ranking.stream().filter(builder -> builder.points() == most)
                .map(builder -> builder.player).toList();
        for (Builder builder : ranking) {
            broadcast(ChatColor.YELLOW + builder.player.getName() + ": " + builder.points() + " points");
        }
        Bukkit.broadcastMessage(ChatColor.AQUA + winners.stream().map(Player::getName)
                .collect(Collectors.joining(" and ")) + " won Build Battle with the theme " + theme + "!");
        endGame();
        for (Player winner : winners) {
            // Dead players lose what is in their inventory
            for (ItemStack rest : winner.isDead() ? List.of(reward.clone())
                    : winner.getInventory().addItem(reward.clone()).values()) {
                winner.getWorld().dropItemNaturally(winner.getLocation(), rest);
            }
        }
    }

    private void endGame() {
        joined.clear();
        if (!isRunning()) {
            return;
        }
        task.cancel();
        task = null;
        bar.removeAll();
        active().forEach(builder -> restore(builder.player));
        builders.forEach(builder -> builder.plot.clear());
        builders.clear();
        shown = null;
        saveUsedPlots(0);
    }

    private void broadcast(String message) {
        active().forEach(builder -> builder.player.sendMessage(message));
    }

    /** Returns null for everybody who does not play. */
    private Builder builderOf(Entity entity) {
        for (Builder builder : builders) {
            if (!builder.left && builder.player.equals(entity)) {
                return builder;
            }
        }
        return null;
    }

    private Plot plotFor(Builder builder) {
        return shown == null ? builder.plot : shown.plot;
    }

    private boolean mayChange(Player player, Block block) {
        Builder builder = builderOf(player);
        return builder == null || shown == null && builder.plot.contains(block);
    }

    private boolean belongsToAPlot(Block block) {
        return builders.stream().anyMatch(builder -> builder.plot.contains(block)
                || builder.plot.contains(block.getRelative(0, 1, 0)));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        boolean playing = builderOf(event.getPlayer()) != null;
        // A bed or a door has a second half, which could be outside
        boolean halfOutside = event instanceof BlockMultiPlaceEvent multi && multi.getReplacedBlockStates().stream()
                .anyMatch(state -> !mayChange(event.getPlayer(), state.getBlock()));
        if (halfOutside || !mayChange(event.getPlayer(), event.getBlock())
                || playing && FORBIDDEN.contains(event.getBlock().getType())
                || !playing && belongsToAPlot(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!mayChange(event.getPlayer(), event.getBlock())
                || builderOf(event.getPlayer()) == null && belongsToAPlot(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onClick(PlayerInteractEvent event) {
        Builder builder = builderOf(event.getPlayer());
        if (builder == null) {
            return;
        }
        if (shown != null) {
            event.setCancelled(true);
            int vote = event.getItem() == null ? -1 : VOTES.indexOf(event.getItem().getType());
            // An own vote is not possible. The player could still have such a block.
            if (vote >= 0 && builder != shown && event.getHand() == EquipmentSlot.HAND) {
                shown.votes.put(builder.player.getUniqueId(), vote + 1);
                builder.player.sendMessage(ChatColor.GREEN + "You gave " + (vote + 1)
                        + (vote == 0 ? " point." : " points."));
            }
        } else if (event.getItem() != null && !event.getItem().getType().isBlock()) {
            // No water, no boats, no monsters
            event.setUseItemInHand(Event.Result.DENY);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onClickEntity(PlayerInteractEntityEvent event) {
        cancelFor(event.getPlayer(), event);
    }

    // The click on an armor stand is an event of its own
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        cancelFor(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        cancelFor(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        cancelFor(event.getEntity(), event);
    }

    // Items from the creative mode must not get into a chest
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        cancelFor(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        cancelFor(event.getEntity(), event);
        if (event instanceof EntityDamageByEntityEvent hit) {
            cancelFor(hit.getDamager(), event);
        }
    }

    private void cancelFor(Entity entity, Cancellable event) {
        if (builderOf(entity) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Builder builder = builderOf(event.getPlayer());
        if (builder == null || event.getTo() == null || plotFor(builder).isNear(event.getTo())) {
            return;
        }
        event.setTo(plotFor(builder).isNear(event.getFrom()) ? event.getFrom() : plotFor(builder).middle());
    }

    // Nobody leaves with things from the creative mode
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (!teleporting) {
            cancelFor(event.getPlayer(), event);
        }
    }

    // After a crash
    @EventHandler(priority = EventPriority.LOW)
    public void onJoin(PlayerJoinEvent event) {
        restore(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        leave(player, player.getName() + " left the game.");
    }

    // For example /kill, which is not damage that can be stopped
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (builderOf(event.getEntity()) != null) {
            event.getDrops().clear();
            event.setDroppedExp(0);
            event.setKeepLevel(true);
            leave(event.getEntity(), event.getEntity().getName() + " died and is out.");
        }
    }

    private void leave(Player player, String message) {
        Builder builder = builderOf(player);
        if (builder == null) {
            return;
        }
        builder.left = true;
        bar.removePlayer(player);
        restore(player);
        broadcast(ChatColor.YELLOW + message);
        if (active().size() < MIN_PLAYERS) {
            broadcast(ChatColor.YELLOW + "There are not enough players anymore.");
            endGame();
        } else if (builder == shown) {
            showNext();
        }
    }
}
