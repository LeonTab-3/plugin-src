package com.leontab.slimesoccer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SlimeSoccerPluginTest {

    private ServerMock server;
    private SlimeSoccerPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SlimeSoccerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "soccer.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("soccer");
        friend.performCommand("soccer");
        player.performCommand("soccer start");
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

    private void shoot(double x) {
        Location goal = game.ball().getLocation();
        goal.setX(goal.getX() + x);
        game.ball().teleport(goal);
        server.getScheduler().performTicks(20);
    }

    @Test
    void threeGoalsWin() {
        assertEquals(0, game.teamOf(player));
        shoot(16);
        assertTrue(heard(player).contains("§6Goal for red! 1:0"));
        shoot(-16);
        assertTrue(heard(player).contains("§6Goal for blue! 1:1"));
        shoot(16);
        shoot(16);
        assertTrue(heard(player).contains("§6Player won Slime Soccer!"));
        assertTrue(game.ball().isDead());
    }

    @Test
    void theBallCannotDie() {
        EntityDamageEvent event = new EntityDamageEvent(game.ball(), EntityDamageEvent.DamageCause.FIRE, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
