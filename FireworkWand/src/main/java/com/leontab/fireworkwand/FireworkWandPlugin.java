package com.leontab.fireworkwand;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class FireworkWandPlugin extends JavaPlugin implements Listener {

    private SpecialItem wand;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "harmless");
        wand = new SpecialItem(this, "fireworkwand", Material.STICK, "Firework wand", "Every day is a party")
                .craftedFrom(1, "GFG", " P ", " S ", Map.of('G', Material.GUNPOWDER, 'F', Material.FIREWORK_STAR, 'P',
                        Material.PAPER, 'S', Material.STICK));
        new RightClick(this, wand, getConfig().getDouble("cooldown", 1.5), this::shoot);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return wand.give(sender, args);
    }

    static FireworkEffect effect() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        FireworkEffect.Type[] types = FireworkEffect.Type.values();
        FireworkEffect.Builder builder = FireworkEffect.builder().with(types[random.nextInt(types.length)])
                .flicker(random.nextBoolean()).trail(random.nextBoolean());
        for (int i = 0; i < 1 + random.nextInt(3); i++) {
            builder.withColor(Color.fromRGB(random.nextInt(0x1000000)));
        }
        return builder.withFade(Color.fromRGB(random.nextInt(0x1000000))).build();
    }

    private void shoot(Player player) {
        Firework firework = player.getWorld().spawn(player.getLocation().add(0, 1, 0), Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(effect());
        meta.setPower(ThreadLocalRandom.current().nextInt(1, 3));
        firework.setFireworkMeta(meta);
        firework.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }
}
