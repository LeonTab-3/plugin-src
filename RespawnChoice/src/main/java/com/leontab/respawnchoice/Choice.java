package com.leontab.respawnchoice;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

class Choice extends Menu {

    static final int BED = 11;
    static final int SPAWN = 13;
    static final int FIRST_FRIEND = 18;

    private final RespawnChoicePlugin plugin;
    private final List<Player> friends = new ArrayList<>();

    Choice(RespawnChoicePlugin plugin, Player player) {
        super(4, "Where do you want to begin?");
        this.plugin = plugin;
        set(BED, Material.RED_BED, "Your bed", player.getBedSpawnLocation() == null
                ? ChatColor.RED + "You have none" : "");
        set(SPAWN, Material.GRASS_BLOCK, "World spawn");
        set(15, Material.BARRIER, "Stay here");
        for (Player other : player.getServer().getOnlinePlayers()) {
            if (!other.equals(player) && player.canSee(other) && friends.size() < 18) {
                set(FIRST_FRIEND + friends.size(), Material.PLAYER_HEAD, other.getName(),
                        ChatColor.GRAY + "Ask this player");
                friends.add(other);
            }
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int friend = slot - FIRST_FRIEND;
        if (slot == BED && player.getBedSpawnLocation() != null) {
            player.teleport(player.getBedSpawnLocation());
        } else if (slot == SPAWN) {
            player.teleport(player.getServer().getWorlds().get(0).getSpawnLocation());
        } else if (friend >= 0 && friend < friends.size() && friends.get(friend).isOnline()) {
            plugin.ask(player, friends.get(friend));
        } else if (slot != 15) {
            return;
        }
        player.closeInventory();
    }
}
