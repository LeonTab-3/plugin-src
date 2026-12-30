package com.leontab.splegg;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.player.PlayerMoveEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpleggPluginTest {

    private ServerMock server;
    private SpleggPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SpleggPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "splegg.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("splegg");
        friend.performCommand("splegg");
        player.performCommand("splegg start");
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

    @Test
    void theFloorBreaksAndComesBack() {
        Block below = player.getLocation().subtract(0, 1, 0).getBlock();
        assertEquals(Material.TERRACOTTA, below.getType());
        game.destroy(below);
        assertEquals(Material.AIR, below.getType());
        game.end();
        assertEquals(Material.AIR, player.getWorld().getBlockAt(0, below.getY(), 0).getType());
    }

    @Test
    void whoFallsIsOut() {
        Location low = friend.getLocation().subtract(0, 10, 0);
        friend.setLocation(low);
        server.getPluginManager().callEvent(new PlayerMoveEvent(friend, low, low));
        server.getScheduler().performOneTick();
        assertTrue(heard(player).containsAll(List.of("§eFriend fell down.", "§6Player won Splegg!")));
    }
}
