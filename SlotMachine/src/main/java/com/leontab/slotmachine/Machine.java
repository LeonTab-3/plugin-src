package com.leontab.slotmachine;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Machine extends Menu {

    private static final Material[] PICTURES = {Material.SWEET_BERRIES, Material.MELON_SLICE, Material.BELL,
            Material.NETHER_STAR};
    // How often the pictures are on each of the three wheels
    private static final int[] WEIGHTS = {5, 4, 3, 1};
    private static final int[] WHEELS = {12, 13, 14};
    private static final int LEVER = 22;

    private final JavaPlugin plugin;
    private final int price;
    private final List<Integer> prizes;
    private boolean spinning;

    Machine(JavaPlugin plugin) {
        super(3, "Slot machine");
        this.plugin = plugin;
        price = Math.max(1, Math.min(64, plugin.getConfig().getInt("price", 1)));
        prizes = plugin.getConfig().getIntegerList("prizes");
        for (int wheel : WHEELS) {
            set(wheel, Material.NETHER_STAR, " ");
        }
        showLever();
    }

    private void showLever() {
        set(LEVER, Material.LEVER, "Pull (" + price + " diamonds)");
        for (int picture = 0; picture < PICTURES.length; picture++) {
            set(picture, PICTURES[picture], "3 of these: " + prizeOf(picture) + " diamonds");
        }
    }

    private int prizeOf(int picture) {
        return picture < prizes.size() ? Math.max(0, Math.min(2000, prizes.get(picture))) : 0;
    }

    static int turnWheel() {
        int number = ThreadLocalRandom.current().nextInt(IntStream.of(WEIGHTS).sum());
        int picture = 0;
        while (number >= WEIGHTS[picture]) {
            number -= WEIGHTS[picture++];
        }
        return picture;
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot != LEVER || spinning) {
            return;
        }
        ItemStack cost = new ItemStack(Material.DIAMOND, price);
        if (!player.getInventory().containsAtLeast(cost, price)) {
            player.sendMessage(ChatColor.RED + "You need " + price + " diamonds.");
            return;
        }
        player.getInventory().removeItem(cost);
        play(player, new int[]{turnWheel(), turnWheel(), turnWheel()});
    }

    /** The result is already sure, the wheels only make it exciting. So closing the menu does not lose anything. */
    void play(Player player, int[] result) {
        spinning = true;
        if (result[0] == result[1] && result[1] == result[2]) {
            pay(player, prizeOf(result[0]));
        }
        for (int step = 1; step <= 3; step++) {
            int wheel = step - 1;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                set(WHEELS[wheel], PICTURES[result[wheel]], " ");
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                spinning = wheel < 2;
                if (wheel == 2) {
                    boolean won = result[0] == result[1] && result[1] == result[2];
                    player.sendMessage(won ? ChatColor.GREEN + "You win " + prizeOf(result[0]) + " diamonds!"
                            : ChatColor.GRAY + "Nothing this time.");
                }
            }, step * 10L);
        }
    }

    private static void pay(Player player, int diamonds) {
        for (int left = diamonds; left > 0; left -= 64) {
            ItemStack stack = new ItemStack(Material.DIAMOND, Math.min(64, left));
            for (ItemStack rest : player.getInventory().addItem(stack).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }
}
