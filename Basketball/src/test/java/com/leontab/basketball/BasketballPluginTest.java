package com.leontab.basketball;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BasketballPluginTest {

    private ServerMock server;
    private BasketballPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BasketballPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "basketball.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("basketball");
        friend.performCommand("basketball");
        player.performCommand("basketball start");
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

    private void hit(Block block) {
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        ball.setShooter(player);
        server.getPluginManager().callEvent(new ProjectileHitEvent(ball, block));
    }

    private Block basket(int x) {
        return game.sky().getBlock().getRelative(x - 12, 5, 22);
    }

    @Test
    void theBasketCounts() {
        assertEquals(Material.HOPPER, basket(12).getType());
        hit(basket(12).getRelative(BlockFace.DOWN));
        assertEquals(List.of(), heard(player));
        hit(basket(12));
        assertEquals(List.of("§a3 of 30 points."), heard(player));
        game.moveBasket(5);
        assertEquals(Material.AIR, basket(12).getType());
        assertEquals(Material.HOPPER, basket(5).getType());
        for (int i = 0; i < 9; i++) {
            hit(basket(5));
        }
        assertTrue(heard(friend).contains("§6Player won Basketball!"));
    }

    @Test
    void farAwayCountsMore() {
        assertEquals(1, Game.value(5));
        assertEquals(2, Game.value(12));
        assertEquals(3, Game.value(17));
    }
}
