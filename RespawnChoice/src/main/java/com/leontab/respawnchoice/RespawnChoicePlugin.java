package com.leontab.respawnchoice;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RespawnChoicePlugin extends JavaPlugin implements Listener {

    private record Question(Player from, long until) {
    }

    private final Map<UUID, Question> questions = new HashMap<>(); // Who is asked

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (event.getRespawnReason() == PlayerRespawnEvent.RespawnReason.DEATH && getConfig().getBoolean("menu",
                true)) {
            // The player is not back in the world yet
            getServer().getScheduler().runTaskLater(this, () -> {
                if (event.getPlayer().isOnline()) {
                    new Choice(this, event.getPlayer()).open(event.getPlayer());
                }
            }, 5);
        }
    }

    void ask(Player player, Player friend) {
        questions.put(friend.getUniqueId(), new Question(player, System.currentTimeMillis() + 10_000));
        player.sendMessage(ChatColor.YELLOW + "You asked " + friend.getName() + ".");
        friend.sendMessage(ChatColor.GOLD + player.getName()
                + " wants to come to you after a death. Sneak to say yes.");
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Question question = event.isSneaking() ? questions.remove(event.getPlayer().getUniqueId()) : null;
        if (question != null && question.until() > System.currentTimeMillis() && question.from().isOnline()) {
            question.from().teleport(event.getPlayer());
            question.from().sendMessage(ChatColor.GREEN + "You are with " + event.getPlayer().getName() + " again.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        questions.remove(event.getPlayer().getUniqueId());
    }
}
