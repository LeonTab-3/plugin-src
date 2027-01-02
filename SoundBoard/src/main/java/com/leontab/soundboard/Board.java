package com.leontab.soundboard;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;

class Board extends Menu {

    record Entry(Material icon, String name, Sound sound) {
    }

    static final List<Entry> ENTRIES = List.of(
            new Entry(Material.PLAYER_HEAD, "Burp", Sound.ENTITY_PLAYER_BURP),
            new Entry(Material.EMERALD, "Hmm", Sound.ENTITY_VILLAGER_AMBIENT),
            new Entry(Material.BARRIER, "No!", Sound.ENTITY_VILLAGER_NO),
            new Entry(Material.LIME_DYE, "Yes!", Sound.ENTITY_VILLAGER_YES),
            new Entry(Material.FIREWORK_ROCKET, "Hooray", Sound.ENTITY_VILLAGER_CELEBRATE),
            new Entry(Material.TOTEM_OF_UNDYING, "Saved", Sound.ITEM_TOTEM_USE),
            new Entry(Material.GOAT_HORN, "Goat", Sound.ENTITY_GOAT_SCREAMING_AMBIENT),
            new Entry(Material.SWEET_BERRIES, "Fox", Sound.ENTITY_FOX_SCREECH),
            new Entry(Material.STRING, "Meow", Sound.ENTITY_CAT_AMBIENT),
            new Entry(Material.GHAST_TEAR, "Ghast", Sound.ENTITY_GHAST_SCREAM),
            new Entry(Material.GUNPOWDER, "Creeper", Sound.ENTITY_CREEPER_PRIMED),
            new Entry(Material.TNT, "Boom", Sound.ENTITY_GENERIC_EXPLODE),
            new Entry(Material.DRAGON_HEAD, "Dragon", Sound.ENTITY_ENDER_DRAGON_GROWL),
            new Entry(Material.ENDER_PEARL, "Stare", Sound.ENTITY_ENDERMAN_STARE),
            new Entry(Material.ANVIL, "Anvil", Sound.BLOCK_ANVIL_LAND),
            new Entry(Material.BELL, "Bell", Sound.BLOCK_BELL_USE),
            new Entry(Material.DIAMOND, "Level up", Sound.ENTITY_PLAYER_LEVELUP),
            new Entry(Material.GLASS_BOTTLE, "Witch", Sound.ENTITY_WITCH_CELEBRATE));

    private final int radius;
    private final Cooldown cooldown;

    Board(int radius, Cooldown cooldown) {
        super(2, "Sounds");
        this.radius = radius;
        this.cooldown = cooldown;
        for (int slot = 0; slot < ENTRIES.size(); slot++) {
            set(slot, ENTRIES.get(slot).icon, ENTRIES.get(slot).name);
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot >= ENTRIES.size() || !cooldown.use(player)) {
            return;
        }
        for (Player other : player.getWorld().getPlayers()) {
            if (other.getLocation().distanceSquared(player.getLocation()) <= radius * radius) {
                other.playSound(player.getLocation(), ENTRIES.get(slot).sound, Math.max(1, radius / 16f), 1);
            }
        }
    }
}
