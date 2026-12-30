package com.leontab.memorygame;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

class Cards extends Menu {

    private static final List<Material> PICTURES = List.of(Material.DIAMOND, Material.APPLE, Material.BONE,
            Material.COMPASS, Material.EGG, Material.FEATHER, Material.GOLD_INGOT, Material.LAVA_BUCKET,
            Material.MELON_SLICE, Material.NAME_TAG, Material.PUMPKIN, Material.REDSTONE, Material.SLIME_BALL,
            Material.TNT, Material.EMERALD, Material.CAKE, Material.TORCH, Material.SUNFLOWER);

    final List<Material> cards = new ArrayList<>();
    private final Set<Integer> found = new HashSet<>();
    private final JavaPlugin plugin;
    private final Record record;
    private int first = -1;
    private boolean waiting;
    private int tries;

    Cards(JavaPlugin plugin, Record record) {
        super(4, "Memory");
        this.plugin = plugin;
        this.record = record;
        cards.addAll(PICTURES);
        cards.addAll(PICTURES);
        Collections.shuffle(cards);
        IntStream.range(0, cards.size()).forEach(this::hide);
    }

    private void hide(int slot) {
        set(slot, Material.BLUE_STAINED_GLASS_PANE, "?");
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (waiting || slot == first || found.contains(slot)) {
            return;
        }
        set(slot, cards.get(slot), " ");
        if (first < 0) {
            first = slot;
            return;
        }
        int before = first;
        first = -1;
        tries++;
        if (cards.get(before) == cards.get(slot)) {
            found.addAll(List.of(before, slot));
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
            if (found.size() == cards.size()) {
                player.sendMessage(ChatColor.GREEN + "You found all pairs with " + tries + " tries!");
                record.add(player, tries);
            }
            return;
        }
        waiting = true;
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            hide(before);
            hide(slot);
            waiting = false;
        }, 20);
    }
}
