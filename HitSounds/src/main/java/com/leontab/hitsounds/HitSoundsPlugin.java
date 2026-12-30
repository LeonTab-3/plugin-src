package com.leontab.hitsounds;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;

public class HitSoundsPlugin extends JavaPlugin implements Listener {

    enum Tone {
        NONE(Material.BARRIER, null, 1), DING(Material.BELL, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1),
        PLING(Material.NOTE_BLOCK, Sound.BLOCK_NOTE_BLOCK_PLING, 2),
        COW(Material.COW_SPAWN_EGG, Sound.ENTITY_COW_HURT, 1), CAT(Material.CAT_SPAWN_EGG, Sound.ENTITY_CAT_AMBIENT,
        1.5f),
        ANVIL(Material.ANVIL, Sound.BLOCK_ANVIL_LAND, 1.8f), GLASS(Material.GLASS, Sound.BLOCK_GLASS_BREAK, 1.2f),
        SLIME(Material.SLIME_BALL, Sound.ENTITY_SLIME_SQUISH, 1), BONE(Material.BONE, Sound.ENTITY_SKELETON_HURT, 1.3f);

        final Material icon;
        final Sound sound;
        final float pitch;

        Tone(Material icon, Sound sound, float pitch) {
            this.icon = icon;
            this.sound = sound;
            this.pitch = pitch;
        }

        void play(Player player) {
            if (sound != null) {
                player.playSound(player.getLocation(), sound, 1, pitch);
            }
        }
    }

    private class Picker extends Menu {

        Picker() {
            super(1, "Hit sounds");
            for (Tone tone : Tone.values()) {
                set(tone.ordinal(), tone.icon, name(tone));
            }
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            if (slot < Tone.values().length) {
                Tone tone = Tone.values()[slot];
                player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, slot);
                tone.play(player);
                player.sendMessage(ChatColor.GREEN + "Your hit sound: " + name(tone));
            }
        }
    }

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "sound");
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    static String name(Tone tone) {
        return tone.name().charAt(0) + tone.name().substring(1).toLowerCase(Locale.ROOT);
    }

    Tone tone(Player player) {
        int number = player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
        return number >= 0 && number < Tone.values().length ? Tone.values()[number] : Tone.NONE;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Picker().open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object source = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (source instanceof Player player && event.getEntity() instanceof Player
                && !player.equals(event.getEntity())) {
            tone(player).play(player);
        }
    }
}
