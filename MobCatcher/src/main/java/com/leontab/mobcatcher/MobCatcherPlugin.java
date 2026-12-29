package com.leontab.mobcatcher;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;

public class MobCatcherPlugin extends JavaPlugin implements Listener {

    // A mob that carries a full ball could be caught again and again, until the item is too big for the server
    private static final int MAX_BYTES = 16 * 1024;

    private final Set<String> notAllowed = new HashSet<>();
    private NamespacedKey key; // On every ball
    private NamespacedKey typeKey; // Only on full ones
    private NamespacedKey dataKey;
    // The tests replace these two
    Function<Entity, byte[]> save = entity -> Bukkit.getUnsafe().serializeEntity(entity);
    BiPredicate<byte[], Location> spawn = (data, place) ->
            Bukkit.getUnsafe().deserializeEntity(data, place.getWorld()).spawnAt(place);

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "ball");
        typeKey = new NamespacedKey(this, "type");
        dataKey = new NamespacedKey(this, "data");
        notAllowed.clear();
        getConfig().getStringList("not-allowed").forEach(type -> notAllowed.add(type.toUpperCase(Locale.ROOT)));
        ShapedRecipe recipe = new ShapedRecipe(key, createBall());
        recipe.shape(" I ", "IEI", " I ");
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('E', Material.ENDER_PEARL);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(key);
    }

    ItemStack createBall() {
        return createBall(ChatColor.GOLD + "Mob Ball", "Right-click a mob to catch it", data -> { });
    }

    private ItemStack createBall(String name, String text, Consumer<PersistentDataContainer> change) {
        ItemStack ball = new ItemStack(Material.FIREWORK_STAR);
        ItemMeta meta = ball.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(List.of(ChatColor.GRAY + text));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        change.accept(meta.getPersistentDataContainer());
        ball.setItemMeta(meta);
        return ball;
    }

    private boolean isBall(ItemStack item) {
        return item != null && item.getType() == Material.FIREWORK_STAR && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    boolean isFull(ItemStack item) {
        return isBall(item) && item.getItemMeta().getPersistentDataContainer().has(dataKey,
                PersistentDataType.BYTE_ARRAY);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Mob Ball: " + ChatColor.YELLOW + "craft it from an ender pearl with four "
                + "iron ingots around it. Right-click a mob to catch it and a block to let it out. "
                + "You can use the ball again and again.");
        return true;
    }

    // Protected areas cancel the click before this
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClickMob(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack ball = player.getInventory().getItemInMainHand();
        if (event.getHand() != EquipmentSlot.HAND || !(event.getRightClicked() instanceof Mob mob) || !isBall(ball)) {
            return;
        }
        event.setCancelled(true); // Otherwise a villager would start to trade
        String problem = findProblem(player, mob, ball);
        if (problem != null) {
            player.sendMessage(ChatColor.RED + problem);
            return;
        }
        byte[] data = save.apply(mob);
        if (data.length > MAX_BYTES) {
            player.sendMessage(ChatColor.RED + "This mob carries too much.");
            return;
        }
        String type = mob.getType().name();
        String name = mob.getCustomName() != null ? mob.getCustomName() : describe(type);
        mob.remove();
        exchange(player, ball, createBall(ChatColor.GOLD + "Mob Ball: " + ChatColor.WHITE + name,
                "Right-click a block to let it out", values -> {
                    values.set(typeKey, PersistentDataType.STRING, type);
                    values.set(dataKey, PersistentDataType.BYTE_ARRAY, data);
                }));
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 0.5f);
    }

    /** Returns null if the player can catch it. */
    private String findProblem(Player player, Mob mob, ItemStack ball) {
        if (!player.hasPermission("mobcatcher.use")) {
            return "You are not allowed to do this.";
        }
        if (isFull(ball)) {
            return "There already is a mob in this ball.";
        }
        if (mob instanceof Tameable pet && pet.isTamed() && !player.equals(pet.getOwner())) {
            return "This animal belongs to somebody else.";
        }
        // Mobs that are never saved belong to a game or to another plugin
        if (notAllowed.contains(mob.getType().name()) || !mob.isPersistent()) {
            return "You cannot catch this mob.";
        }
        if (mob.isDead() || mob.isInsideVehicle() || !mob.getPassengers().isEmpty() || mob.isLeashed()) {
            return "This mob cannot be caught right now.";
        }
        return null;
    }

    private static String describe(String type) {
        String name = type.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    /** Takes one ball out of the hand and gives the other one. */
    private void exchange(Player player, ItemStack old, ItemStack ball) {
        if (old.getAmount() == 1) {
            player.getInventory().setItemInMainHand(ball);
            return;
        }
        old.setAmount(old.getAmount() - 1);
        for (ItemStack rest : player.getInventory().addItem(ball).values()) {
            player.getWorld().dropItem(player.getLocation(), rest);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClickBlock(PlayerInteractEvent event) {
        ItemStack ball = event.getItem();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND || !isFull(ball)) {
            return;
        }
        Player player = event.getPlayer();
        event.setCancelled(true);
        Block free = event.getClickedBlock().getRelative(event.getBlockFace());
        // Under a ceiling or inside a wall the mob would suffocate
        if (free.getType().isSolid() || free.getRelative(BlockFace.UP).getType().isSolid()) {
            player.sendMessage(ChatColor.RED + "There is not enough room.");
            return;
        }
        PersistentDataContainer values = ball.getItemMeta().getPersistentDataContainer();
        if (free.getWorld().getDifficulty() == Difficulty.PEACEFUL
                && isMonster(values.get(typeKey, PersistentDataType.STRING))) {
            player.sendMessage(ChatColor.RED + "Monsters disappear in a peaceful world.");
            return;
        }
        Location place = free.getLocation().add(0.5, 0, 0.5);
        place.setYaw(player.getLocation().getYaw() + 180); // It looks at the player
        // Other plugins can stop it. Then it stays in the ball.
        if (spawn.test(values.get(dataKey, PersistentDataType.BYTE_ARRAY), place)) {
            exchange(player, ball, createBall());
            player.playSound(place, Sound.ENTITY_CHICKEN_EGG, 1, 0.5f);
        } else {
            player.sendMessage(ChatColor.RED + "It does not want to come out here.");
        }
    }

    private static boolean isMonster(String type) {
        Class<?> mob = EntityType.valueOf(type).getEntityClass();
        return mob != null && Enemy.class.isAssignableFrom(mob);
    }

    // Nobody loses a mob in a firework
    @EventHandler
    public void onCraft(PrepareItemCraftEvent event) {
        if (Arrays.stream(event.getInventory().getMatrix()).anyMatch(this::isBall)) {
            event.getInventory().setResult(null);
        }
    }
}
