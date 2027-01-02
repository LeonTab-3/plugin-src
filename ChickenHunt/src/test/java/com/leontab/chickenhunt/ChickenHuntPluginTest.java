package com.leontab.chickenhunt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChickenHuntPluginTest {

    private ServerMock server;
    private ChickenHuntPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChickenHuntPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "chickenhunt.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("chickenhunt");
        friend.performCommand("chickenhunt");
        player.performCommand("chickenhunt start");
        game = plugin.game;
        heard(player);
        heard(friend);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static List<String> heard(PlayerMock who) {
        List<String> texts = new ArrayList<>();
        for (String text = who.nextMessage(); text != null; text = who.nextMessage()) {
            texts.add(text);
        }
        return texts;
    }

    private void shoot(boolean golden) {
        Chicken chicken = game.spawn(player.getLocation().add(0, 10, 0), golden);
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        ball.setShooter(player);
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(ball, chicken,
                EntityDamageEvent.DamageCause.PROJECTILE, 5));
        assertTrue(chicken.isDead());
    }

    @Test
    void goldenChickensCountMore() {
        shoot(false);
        assertEquals(List.of("§a+1 (1)"), heard(player));
        shoot(true);
        assertEquals(List.of("§a+5 (6)"), heard(player));
        server.getScheduler().performTicks(121 * 20);
        assertTrue(heard(player).contains("§6Player won Chicken Hunt!"));
    }

    @Test
    void onlyPlayersInTheGameScore() {
        PlayerMock viewer = server.addPlayer("Viewer");
        Chicken chicken = game.spawn(player.getLocation().add(0, 10, 0), false);
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        ball.setShooter(viewer);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(ball, chicken,
                EntityDamageEvent.DamageCause.PROJECTILE, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertFalse(chicken.isDead());
        game.end();
        assertTrue(chicken.isDead());
    }
}
