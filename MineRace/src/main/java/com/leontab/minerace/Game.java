package com.leontab.minerace;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

class Game extends Match {

    private static final Map<Material, Integer> VALUE = Map.of(Material.COAL_ORE, 1, Material.IRON_ORE, 2,
            Material.GOLD_ORE, 3, Material.EMERALD_ORE, 5, Material.DIAMOND_ORE, 8);

    private Location start;
    private int size;

    Game(JavaPlugin plugin) {
        super(plugin, "Mine Race", "minerace", 2);
    }

    static Material block(Random random) {
        int number = random.nextInt(100);
        return number < 5 ? Material.COAL_ORE : number < 9 ? Material.IRON_ORE : number < 11 ? Material.GOLD_ORE
                : number < 12 ? Material.EMERALD_ORE : number < 13 ? Material.DIAMOND_ORE : Material.STONE;
    }

    @Override
    void prepare() {
        start = sky();
        size = Math.max(5, Math.min(15, plugin.getConfig().getInt("size", 9)));
        floor = start.getY() - 5;
        long seed = ThreadLocalRandom.current().nextLong();
        for (int cube = 0; cube < points.size(); cube++) {
            Location corner = corner(cube);
            change(corner.clone().add(-1, -1, -1), size + 2, 1, size + 2, Material.BEDROCK);
            Random random = new Random(seed);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    for (int z = 0; z < size; z++) {
                        change(corner.getBlock().getRelative(x, y, z), block(random));
                    }
                }
            }
        }
    }

    private Location corner(int cube) {
        return start.clone().add(cube * (size + 5), 0, 0);
    }

    @Override
    Location spawnOf(Player player) {
        int cube = Math.max(0, List.copyOf(points.keySet()).indexOf(player));
        return corner(cube).add(size / 2.0, size, size / 2.0);
    }

    @Override
    void equip(Player player) {
        ItemStack pickaxe = new ItemStack(Material.IRON_PICKAXE);
        pickaxe.addUnsafeEnchantment(Enchantment.DIG_SPEED, 3);
        ItemMeta meta = pickaxe.getItemMeta();
        meta.setUnbreakable(true);
        pickaxe.setItemMeta(meta);
        player.getInventory().addItem(pickaxe);
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 20 * 3600, 0, true, false));
        player.sendMessage(ChatColor.AQUA + "Dig! Diamonds count the most.");
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        // Placing stone back would be pointless, but nobody has blocks anyway
        Integer value = VALUE.get(block.getType());
        if (value != null) {
            int now = points.merge(player, value, Integer::sum);
            player.sendMessage(ChatColor.GREEN + "+" + value + ", you have " + now + " points.");
        }
        return block.getType() != Material.BEDROCK;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMined(BlockBreakEvent event) {
        if (points.containsKey(event.getPlayer())) {
            event.setDropItems(false);
            event.setExpToDrop(0);
        }
    }
}
