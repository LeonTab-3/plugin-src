package com.leontab.pillarsoffortune;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityPlaceEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** A round that players join with a command. They need an empty inventory, so nobody can lose their own items. */
abstract class Match implements Listener {

    private record Before(Location place, GameMode mode) {
    }

    final JavaPlugin plugin;
    final Map<Player, Integer> points = new LinkedHashMap<>(); // Everybody who plays
    Location middle; // The first place of this round
    int seconds; // Left in this round
    double floor = Double.NEGATIVE_INFINITY; // Who is below this height has fallen
    private final String title;
    private final String command;
    private final int minimum;
    private final DataFile data; // "spawns"
    private final Set<Player> joined = new LinkedHashSet<>();
    private final Map<UUID, Integer> numbers = new HashMap<>();
    private final Map<UUID, Before> back = new HashMap<>();
    private final Map<Block, BlockData> changed = new LinkedHashMap<>();
    private final List<Entity> entities = new ArrayList<>();
    private List<Location> spawns = List.of();
    private BukkitTask clock;

    Match(JavaPlugin plugin, String title, String command, int minimum) {
        this.plugin = plugin;
        this.title = title;
        this.command = command;
        this.minimum = minimum;
        data = new DataFile(plugin, "spawns.yml");
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    // What the games fill in

    /** Runs before the players come, for example to build something. */
    void prepare() {
    }

    /** Gives a player everything for the game. Runs again after a death. */
    abstract void equip(Player player);

    /** Runs once a second. */
    void tick() {
    }

    void fell(Player player) {
        player.setFallDistance(0);
        player.teleport(spawnOf(player));
    }

    void died(Player victim, Player killer) {
    }

    /** The attacker is null if it was no player. Without this nobody gets hurt. */
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return false;
    }

    boolean allowsBlock(Player player, Block block) {
        return false;
    }

    boolean allowsItems() {
        return false;
    }

    void timeUp() {
        int best = points.values().stream().max(Integer::compare).orElse(0);
        finish(best == 0 ? List.of() : points.keySet().stream().filter(player -> points.get(player) == best).toList());
    }

    // The round

    boolean isRunning() {
        return clock != null;
    }

    /** Counts from 0. It stays the same when others leave, so teams and places do not change. */
    int numberOf(Player player) {
        return numbers.getOrDefault(player.getUniqueId(), 0);
    }

    Location spawnOf(Player player) {
        return spawns.get(numberOf(player) % spawns.size()).clone();
    }

    void say(String text) {
        points.keySet().forEach(player -> player.sendMessage(text));
    }

    boolean run(CommandSender sender, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (args.length > 1 || !List.of("", "start", "stop", "addspawn", "clearspawns").contains(action)) {
            return false;
        }
        if (action.isEmpty()) {
            if (sender instanceof Player player) {
                join(player);
            } else {
                sender.sendMessage("Only players can join.");
            }
        } else if (!sender.hasPermission(command + ".manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (action.equals("start")) {
            start(sender);
        } else if (action.equals("stop")) {
            sender.sendMessage(isRunning() ? ChatColor.YELLOW + "The round was stopped."
                    : ChatColor.RED + "There is no round.");
            end();
        } else if (action.equals("clearspawns")) {
            data.yaml.set("spawns", null);
            data.save();
            sender.sendMessage(ChatColor.YELLOW + "All places are gone.");
        } else if (sender instanceof Player player) {
            List<String> texts = data.yaml.getStringList("spawns");
            Location place = player.getLocation();
            texts.add(place.getX() + ";" + place.getY() + ";" + place.getZ() + ";" + place.getYaw() + ";"
                    + place.getPitch() + ";" + place.getWorld().getName());
            data.yaml.set("spawns", texts);
            data.save();
            sender.sendMessage(ChatColor.GREEN + "Players can begin here now. Places: " + texts.size());
        }
        return true;
    }

    private void join(Player player) {
        if (isRunning()) {
            player.sendMessage(ChatColor.RED + "A round is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else if (!player.getInventory().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Put all your items into a chest first.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined " + title + " (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /" + command + "!");
        }
    }

    private List<Location> loadSpawns(CommandSender sender) {
        List<Location> result = new ArrayList<>();
        for (String text : data.yaml.getStringList("spawns")) {
            String[] parts = text.split(";", 6);
            World world = Bukkit.getWorld(parts[5]);
            if (world != null) {
                result.add(new Location(world, Double.parseDouble(parts[0]), Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2]), Float.parseFloat(parts[3]), Float.parseFloat(parts[4])));
            }
        }
        if (result.isEmpty() && sender instanceof Player player) {
            result.add(player.getLocation());
        }
        return result;
    }

    private void start(CommandSender sender) {
        // They could have picked up something since they joined
        joined.removeIf(player -> !player.isOnline() || player.isDead() || !player.getInventory().isEmpty());
        List<Location> places = loadSpawns(sender);
        if (isRunning()) {
            sender.sendMessage(ChatColor.RED + "A round is already running.");
        } else if (places.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Set a place first with /" + command + " addspawn.");
        } else if (joined.size() < minimum) {
            sender.sendMessage(ChatColor.RED + "At least " + minimum
                    + " players with an empty inventory have to join with /" + command + ".");
        } else {
            begin(places);
        }
    }

    private void begin(List<Location> places) {
        spawns = places;
        middle = places.get(0).clone();
        floor = Double.NEGATIVE_INFINITY;
        seconds = Math.max(10, Math.min(3600, plugin.getConfig().getInt("seconds", 300)));
        numbers.clear();
        for (Player player : joined) {
            numbers.put(player.getUniqueId(), numbers.size());
            points.put(player, 0);
        }
        joined.clear();
        clock = plugin.getServer().getScheduler().runTaskTimer(plugin, this::second, 20, 20);
        prepare();
        for (Player player : List.copyOf(points.keySet())) {
            back.put(player.getUniqueId(), new Before(player.getLocation(), player.getGameMode()));
            player.closeInventory();
            heal(player);
            player.setGameMode(GameMode.SURVIVAL);
            player.teleport(spawnOf(player));
            equip(player);
        }
    }

    private void second() {
        seconds--;
        entities.removeIf(Entity::isDead);
        tick();
        if (isRunning() && seconds <= 0) {
            timeUp();
        } else if (isRunning() && (seconds == 60 || seconds == 30 || seconds <= 5)) {
            say(ChatColor.YELLOW + "" + seconds + " seconds left.");
        }
    }

    static void heal(Player player) {
        if (!player.isDead()) {
            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        }
        player.setFoodLevel(20);
        player.setFireTicks(0);
        player.setFallDistance(0);
        List.copyOf(player.getActivePotionEffects()).forEach(effect -> player.removePotionEffect(effect.getType()));
    }

    /** Counts a point. Returns true if the player has won with it. */
    boolean score(Player player, int amount, int goal) {
        int now = points.merge(player, amount, Integer::sum);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        if (now >= goal) {
            finish(List.of(player));
            return true;
        }
        player.sendMessage(ChatColor.GREEN + "" + now + " of " + goal + " points.");
        return false;
    }

    /** The player lost. The last one wins. */
    void out(Player player, String text) {
        if (points.containsKey(player)) {
            say(ChatColor.YELLOW + text);
            sendBack(player);
            checkLast();
        }
    }

    void checkLast() {
        if (isRunning() && points.size() <= 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    void finish(List<Player> winners) {
        if (!isRunning()) {
            return;
        }
        Bukkit.broadcastMessage(ChatColor.GOLD + (winners.isEmpty() ? "Nobody won " + title + "."
                : winners.stream().map(Player::getName).collect(Collectors.joining(" and ")) + " won " + title + "!"));
        List<Player> online = List.copyOf(winners);
        end();
        ItemStack reward = Items.parse(plugin, plugin.getConfig().getString("reward", "DIAMOND 5"));
        if (reward != null) {
            online.forEach(player -> Items.give(player, reward));
        }
    }

    void end() {
        if (!isRunning()) {
            joined.clear();
            return;
        }
        clock.cancel();
        clock = null;
        List.copyOf(points.keySet()).forEach(this::sendBack);
        // What breaks because of this is noticed too, so the blocks are only forgotten afterwards
        new LinkedHashMap<>(changed).forEach((block, before) -> block.setBlockData(before));
        changed.clear();
        entities.forEach(Entity::remove);
        entities.clear();
    }

    private void sendBack(Player player) {
        points.remove(player);
        // An ender pearl in the air would bring the player back
        entities.stream().filter(entity -> entity instanceof Projectile shot && player.equals(shot.getShooter()))
                .toList().forEach(Entity::remove);
        player.closeInventory();
        player.getInventory().clear();
        heal(player);
        Before before = back.get(player.getUniqueId());
        if (before != null) {
            player.setGameMode(before.mode);
            // Dead players go back after they respawned
            if (!player.isDead()) {
                back.remove(player.getUniqueId());
                player.teleport(before.place);
            }
        }
    }

    // The arena

    /** A place in the air above the first spawn, for games that build their own arena. */
    Location sky() {
        Location place = new Location(middle.getWorld(), middle.getBlockX(), middle.getBlockY(), middle.getBlockZ());
        place.setY(Math.min(place.getWorld().getMaxHeight() - 30, place.getY() + 50));
        return place;
    }

    /** Changes a block until the round is over. */
    void change(Block block, Material type) {
        if (!changed.containsKey(block)) {
            changed.put(block, block.getBlockData());
        }
        block.setType(type, false);
    }

    void change(Location corner, int width, int height, int depth, Material type) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < depth; z++) {
                    change(corner.getBlock().getRelative(x, y, z), type);
                }
            }
        }
    }

    /** This entity disappears at the end. */
    <T extends Entity> T keep(T entity) {
        entity.setPersistent(false);
        entities.add(entity);
        return entity;
    }

    // Everything that players must not do

    private boolean plays(Object someone) {
        return someone instanceof Player player && points.containsKey(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        joined.remove(event.getPlayer());
        if (plays(event.getPlayer())) {
            out(event.getPlayer(), event.getPlayer().getName() + " left the game.");
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        if (plays(victim)) {
            event.getDrops().clear();
            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.setDroppedExp(0);
            Player killer = plays(victim.getKiller()) && !victim.equals(victim.getKiller()) ? victim.getKiller() : null;
            // The server still works on this death
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (plays(victim)) {
                    died(victim, plays(killer) ? killer : null);
                }
            });
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Before before = back.get(player.getUniqueId());
        if (plays(player)) {
            event.setRespawnLocation(spawnOf(player));
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (plays(player)) {
                    player.getInventory().clear();
                    equip(player);
                }
            });
        } else if (before != null) {
            back.remove(player.getUniqueId());
            event.setRespawnLocation(before.place);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        Entity source = event instanceof EntityDamageByEntityEvent hit ? hit.getDamager() : null;
        Object attacker = source instanceof Projectile projectile ? projectile.getShooter() : source;
        if (event.getEntity() instanceof Player victim) {
            if (plays(victim) != plays(attacker) && attacker instanceof Player
                    || plays(victim) && !allowsDamage(victim, attacker instanceof Player player ? player : null,
                    event)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() != null && event.getTo().getY() < floor && plays(event.getPlayer())) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (plays(event.getPlayer()) && event.getPlayer().getLocation().getY() < floor) {
                    fell(event.getPlayer());
                }
            });
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHunger(FoodLevelChangeEvent event) {
        event.setCancelled(plays(event.getEntity()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (plays(event.getPlayer())) {
            event.setCancelled(!allowsItems());
            entities.add(event.getItemDrop());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        // Nobody else may keep the things of the game
        event.setCancelled(plays(event.getEntity()) ? !allowsItems() : entities.contains(event.getItem()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickupArrow(PlayerPickupArrowEvent event) {
        event.setCancelled(!plays(event.getPlayer()) && entities.contains(event.getArrow()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (plays(event.getPlayer())) {
            // Only chests of the arena, or players could keep the things of the game in their own
            Location place = event.getInventory().getLocation();
            event.setCancelled(!allowsItems() || event.getInventory().getType() == InventoryType.ENDER_CHEST
                    || place == null || !changed.containsKey(place.getBlock()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (plays(event.getPlayer())) {
            // Before the block is gone, so that it comes back at the end
            boolean allowed = allowsBlock(event.getPlayer(), event.getBlock());
            event.setCancelled(!allowed);
            if (allowed) {
                changed.putIfAbsent(event.getBlock(), event.getBlock().getBlockData());
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (plays(event.getPlayer())) {
            boolean allowed = allowsBlock(event.getPlayer(), event.getBlock());
            event.setCancelled(!allowed);
            if (allowed && event instanceof BlockMultiPlaceEvent both) {
                both.getReplacedBlockStates().forEach(state -> changed.putIfAbsent(state.getBlock(),
                        state.getBlockData()));
            } else if (allowed) {
                changed.putIfAbsent(event.getBlock(), event.getBlockReplacedState().getBlockData());
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEmptyBucket(PlayerBucketEmptyEvent event) {
        event.setCancelled(plays(event.getPlayer()) && !changeByHand(event.getPlayer(), event.getBlock()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onFillBucket(PlayerBucketFillEvent event) {
        event.setCancelled(plays(event.getPlayer()) && !changeByHand(event.getPlayer(), event.getBlock()));
    }

    private boolean changeByHand(Player player, Block block) {
        if (!allowsItems() || !allowsBlock(player, block)) {
            return false;
        }
        changed.putIfAbsent(block, block.getBlockData());
        return true;
    }

    /** Water and lava of the arena do not run down into the world. */
    @EventHandler(ignoreCancelled = true)
    public void onFlow(BlockFromToEvent event) {
        if (changed.containsKey(event.getBlock())) {
            if (event.getToBlock().getY() < floor) {
                event.setCancelled(true);
            } else {
                changed.putIfAbsent(event.getToBlock(), event.getToBlock().getBlockData());
            }
        }
    }

    /** Sand that falls out of the arena must not stay in the world. */
    @EventHandler(ignoreCancelled = true)
    public void onFallingBlock(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock)) {
            return;
        }
        if (entities.contains(event.getEntity())) {
            if (event.getBlock().getY() < floor) {
                event.setCancelled(true);
            } else {
                changed.putIfAbsent(event.getBlock(), event.getBlock().getBlockData());
            }
        } else if (changed.containsKey(event.getBlock())) {
            entities.add(event.getEntity());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (limitExplosion(event.blockList(), event.getEntity() instanceof TNTPrimed tnt ? tnt.getSource() : null)) {
            event.setYield(0);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (limitExplosion(event.blockList(), null)) {
            event.setYield(0);
        }
    }

    /** An explosion of the game only breaks the arena. Returns false if it has nothing to do with the game. */
    private boolean limitExplosion(List<Block> blocks, Entity source) {
        if (!plays(source) && blocks.stream().noneMatch(changed::containsKey)) {
            return false;
        }
        blocks.removeIf(block -> !changed.containsKey(block));
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onGrow(StructureGrowEvent event) {
        event.setCancelled(changed.containsKey(event.getLocation().getBlock()));
    }

    // Everything that has to disappear at the end

    /** What falls out of a broken block of the arena. */
    @EventHandler(ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (changed.containsKey(event.getLocation().getBlock())) {
            entities.add(event.getEntity());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onShot(ProjectileLaunchEvent event) {
        if (plays(event.getEntity().getShooter())) {
            entities.add(event.getEntity());
        }
    }

    /** Boats, armor stands and crystals. */
    @EventHandler(ignoreCancelled = true)
    public void onPlaceEntity(EntityPlaceEvent event) {
        if (plays(event.getPlayer())) {
            event.setCancelled(!allowsItems());
            entities.add(event.getEntity());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHang(HangingPlaceEvent event) {
        if (plays(event.getPlayer())) {
            event.setCancelled(!allowsItems());
            entities.add(event.getEntity());
        }
    }

    /** Item frames, armor stands and animals of the world could take the items of the game. */
    @EventHandler(ignoreCancelled = true)
    public void onClickEntity(PlayerInteractEntityEvent event) {
        event.setCancelled(plays(event.getPlayer()) && !(allowsItems() && entities.contains(event.getRightClicked())));
    }

    @EventHandler(ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(plays(event.getPlayer()));
    }

    @EventHandler
    public void onClickBlock(PlayerInteractEvent event) {
        if (event.getClickedBlock() != null && plays(event.getPlayer()) && !allowsItems()) {
            event.setUseInteractedBlock(Event.Result.DENY);
        }
    }
}
