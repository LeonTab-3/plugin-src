package com.leontab.mobbook;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MobBookPlugin extends JavaPlugin implements Listener {

    private static final int PAGE = 45;

    private class Album extends Menu {

        private final Player owner;
        private int page;

        Album(Player owner) {
            super(6, "Mob book");
            this.owner = owner;
            draw();
        }

        private void draw() {
            getInventory().clear();
            for (int i = page * PAGE; i < Math.min(KINDS.size(), (page + 1) * PAGE); i++) {
                EntityType kind = KINDS.get(i);
                int count = count(owner, kind);
                Material egg = Material.matchMaterial(kind.name() + "_SPAWN_EGG");
                set(i % PAGE, count == 0 ? Material.GRAY_DYE : egg == null ? Material.EGG : egg,
                        count == 0 ? "???" : name(kind), count == 0 ? "Not found yet" : "Defeated: " + count);
            }
            long found = KINDS.stream().filter(kind -> count(owner, kind) > 0).count();
            set(49, Material.BOOK, found + " of " + KINDS.size(), "Click for the next page");
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            if (slot == 49) {
                page = (page + 1) * PAGE < KINDS.size() ? page + 1 : 0;
                draw();
            }
        }
    }

    static final List<EntityType> KINDS = Arrays.stream(EntityType.values())
            .filter(kind -> kind.isAlive() && kind.isSpawnable() && kind != EntityType.ARMOR_STAND
                    && kind != EntityType.PLAYER && kind != EntityType.GIANT && kind != EntityType.ILLUSIONER)
            .sorted(Comparator.comparing(Enum::name)).toList();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Album(player).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }

    static String name(EntityType kind) {
        String name = kind.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private NamespacedKey key(EntityType kind) {
        return new NamespacedKey(this, kind.name().toLowerCase(Locale.ROOT));
    }

    int count(Player player, EntityType kind) {
        return player.getPersistentDataContainer().getOrDefault(key(kind), PersistentDataType.INTEGER, 0);
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player != null && KINDS.contains(event.getEntityType())) {
            add(player, event.getEntityType());
        }
    }

    void add(Player player, EntityType kind) {
        int count = count(player, kind) + 1;
        player.getPersistentDataContainer().set(key(kind), PersistentDataType.INTEGER, count);
        if (count == 1) {
            player.sendMessage(ChatColor.GREEN + "New in your mob book: " + name(kind));
            Diamonds.give(player, Math.max(0, getConfig().getInt("first", 1)));
        } else if (getConfig().getIntegerList("steps").contains(count)) {
            player.sendMessage(ChatColor.GOLD + name(kind) + ": " + count + " defeated!");
            Diamonds.give(player, Math.max(0, getConfig().getInt("step-diamonds", 5)));
        }
    }
}
