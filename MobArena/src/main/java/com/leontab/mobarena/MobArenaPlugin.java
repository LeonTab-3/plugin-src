package com.leontab.mobarena;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.logging.Level;

public class MobArenaPlugin extends JavaPlugin implements Listener {

    private static final int PAUSE_SECONDS = 5;

    private final Random random = new Random();
    private final List<EntityType> types = new ArrayList<>();
    private final List<Player> joined = new ArrayList<>();
    // Who is still in, and where they were before the fight
    private final Map<Player, Location> playing = new LinkedHashMap<>();
    private final List<Entity> monsters = new ArrayList<>();
    private int radius;
    private int waves;
    private ItemStack waveReward;
    private ItemStack finalReward;
    private Location middle; // Only during a fight
    private int wave;
    private int pause; // Seconds until the next wave
    private BukkitTask task; // null = no fight

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(5, Math.min(100, getConfig().getInt("radius", 25)));
        waves = Math.max(1, getConfig().getInt("waves", 10));
        waveReward = parseReward("wave-reward", "EMERALD 1", Material.EMERALD, 1);
        finalReward = parseReward("final-reward", "DIAMOND 5", Material.DIAMOND, 5);
        for (String name : getConfig().getStringList("monsters")) {
            try {
                EntityType type = EntityType.valueOf(name.toUpperCase(Locale.ROOT));
                if (type.getEntityClass() != null && Monster.class.isAssignableFrom(type.getEntityClass())) {
                    types.add(type);
                    continue;
                }
            } catch (IllegalArgumentException e) {
                // Handled below
            }
            getLogger().warning("There is no monster called " + name + ", see the config.yml.");
        }
        if (types.isEmpty()) {
            types.add(EntityType.ZOMBIE);
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        endFight();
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

    private ItemStack parseReward(String setting, String normal, Material material, int amount) {
        String line = getConfig().getString(setting, normal);
        String[] parts = line.trim().split("\\s+");
        Material type = Material.matchMaterial(parts[0]);
        try {
            int number = Integer.parseInt(parts[1]);
            if (type != null && type.isItem() && !type.isAir() && number >= 1 && number <= type.getMaxStackSize()) {
                return new ItemStack(type, number);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The " + setting + " \"" + line + "\" in the config.yml is wrong, using " + normal + ".");
        return new ItemStack(material, amount);
    }

    boolean isRunning() {
        return task != null;
    }

    boolean isPlaying(Player player) {
        return playing.containsKey(player);
    }

    List<Entity> getMonsters() {
        return monsters;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (args.length == 0) {
            joinOrLeave(player);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (args.length != 1 || !action.matches("set|start|stop")) {
            return false;
        }
        if (!player.hasPermission("mobarena.manage")) {
            player.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (action.equals("set")) {
            Location here = player.getLocation();
            getConfig().set("arena.world", here.getWorld().getName());
            getConfig().set("arena.x", here.getX());
            getConfig().set("arena.y", here.getY());
            getConfig().set("arena.z", here.getZ());
            saveConfig();
            player.sendMessage(ChatColor.GREEN + "The middle of the arena is here. It needs free and flat ground "
                    + "around it.");
        } else if (action.equals("start")) {
            start(player);
        } else if (isRunning()) {
            broadcast(ChatColor.YELLOW + "The fight was stopped.");
            endFight();
        } else {
            player.sendMessage(ChatColor.RED + "There is no fight.");
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (isRunning()) {
            player.sendMessage(ChatColor.RED + "The fight already began.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.DARK_RED + player.getName() + " joined the mob arena (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /mobarena!");
        }
    }

    private void start(Player sender) {
        World world = Bukkit.getWorld(getConfig().getString("arena.world", ""));
        // Dead players cannot be teleported
        List<Player> ready = joined.stream().filter(player -> !player.isDead()).toList();
        if (isRunning()) {
            sender.sendMessage(ChatColor.RED + "The fight already began.");
        } else if (world == null) {
            sender.sendMessage(ChatColor.RED + "Set the arena first with /mobarena set.");
        } else if (ready.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Somebody has to join with /mobarena.");
        } else {
            middle = new Location(world, getConfig().getDouble("arena.x"), getConfig().getDouble("arena.y"),
                    getConfig().getDouble("arena.z"));
            for (Player player : ready) {
                Location before = player.getLocation();
                player.leaveVehicle();
                if (player.teleport(middle)) {
                    playing.put(player, before);
                }
            }
            joined.clear();
            wave = 0;
            pause = PAUSE_SECONDS;
            task = getServer().getScheduler().runTaskTimer(this, this::everySecond, 20, 20);
            broadcast(ChatColor.DARK_RED + "Get ready! Survive " + waves + " waves. Use your own weapons, and be "
                    + "careful: you lose your items when you die.");
            checkPlayers();
        }
    }

    private void everySecond() {
        // Whoever leaves the arena is out
        for (Player player : List.copyOf(playing.keySet())) {
            Location here = player.getLocation();
            if (!here.getWorld().equals(middle.getWorld()) || here.distanceSquared(middle) > radius * radius) {
                playing.remove(player); // They already are somewhere else, so they stay there
                player.sendMessage(ChatColor.RED + "You left the arena.");
            }
        }
        if (!checkPlayers()) {
            return;
        }
        if (pause > 0) {
            pause--;
            if (pause == 0) {
                wave++;
                spawnWave();
            }
            return;
        }
        monsters.removeIf(monster -> monster.isDead() || !monster.isValid());
        // Monsters that got out must not make the wave endless
        for (Entity monster : monsters) {
            if (monster.getLocation().distanceSquared(middle) > radius * radius) {
                monster.teleport(middle);
            }
        }
        if (monsters.isEmpty()) {
            finishWave();
        }
    }

    private void spawnWave() {
        broadcast(ChatColor.DARK_RED + "Wave " + wave + " of " + waves + "!");
        World world = middle.getWorld();
        for (int i = 0; i < wave + 2 * playing.size(); i++) {
            Entity monster = world.spawnEntity(findPlace(), types.get(random.nextInt(types.size())));
            addMonster(monster);
            // Sometimes a skeleton rides on a spider
            monster.getPassengers().forEach(this::addMonster);
        }
    }

    private void addMonster(Entity monster) {
        monster.setPersistent(false); // Does not stay in the world after a crash
        monsters.add(monster);
    }

    /** Looks for free ground between the middle and the edge. */
    private Location findPlace() {
        for (int i = 0; i < 20; i++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            double distance = radius * (0.3 + random.nextDouble() * 0.4);
            Location place = middle.clone().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
            if (!place.getBlock().getType().isSolid()
                    && !place.getBlock().getRelative(0, 1, 0).getType().isSolid()
                    && place.getBlock().getRelative(0, -1, 0).getType().isSolid()) {
                return place;
            }
        }
        return middle;
    }

    private void finishWave() {
        List<Player> survivors = List.copyOf(playing.keySet());
        survivors.forEach(player -> give(player, waveReward));
        if (wave < waves) {
            pause = PAUSE_SECONDS;
            broadcast(ChatColor.GREEN + "Wave " + wave + " is over. The next one begins in " + PAUSE_SECONDS
                    + " seconds.");
            return;
        }
        Bukkit.broadcastMessage(ChatColor.GOLD + String.join(", ", survivors.stream().map(Player::getName).toList())
                + " survived the mob arena!");
        endFight();
        survivors.forEach(player -> give(player, finalReward));
    }

    private static void give(Player player, ItemStack reward) {
        for (ItemStack rest : player.getInventory().addItem(reward.clone()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    /** Ends the fight if nobody is left. */
    private boolean checkPlayers() {
        if (playing.isEmpty() && isRunning()) {
            Bukkit.broadcastMessage(ChatColor.DARK_RED + "The monsters won"
                    + (wave == 0 ? "." : " in wave " + wave + "."));
            endFight();
        }
        return isRunning();
    }

    private void endFight() {
        if (!isRunning()) {
            return;
        }
        task.cancel();
        task = null;
        monsters.forEach(Entity::remove);
        monsters.clear();
        Map<Player, Location> left = Map.copyOf(playing);
        playing.clear();
        left.forEach((player, location) -> {
            player.setFallDistance(0);
            player.teleport(location);
        });
    }

    private void broadcast(String message) {
        playing.keySet().forEach(player -> player.sendMessage(message));
    }

    // Otherwise the items that a dead player dropped would be gone together with the monster
    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (monsters.contains(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    // Otherwise the arena would be a farm
    @EventHandler(ignoreCancelled = true)
    public void onMonsterDeath(EntityDeathEvent event) {
        if (monsters.contains(event.getEntity())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
    }

    // Zombies and skeletons do not burn in the sun here
    @EventHandler(ignoreCancelled = true)
    public void onBurn(EntityCombustEvent event) {
        if (event.getClass() == EntityCombustEvent.class && monsters.contains(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (playing.remove(event.getEntity()) != null) {
            broadcast(ChatColor.RED + event.getEntity().getName() + " died.");
            checkPlayers();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        Location before = playing.remove(player);
        if (before != null) {
            player.teleport(before);
            checkPlayers();
        }
    }
}
