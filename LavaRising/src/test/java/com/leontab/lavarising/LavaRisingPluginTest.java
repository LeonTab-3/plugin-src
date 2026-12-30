package com.leontab.lavarising;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LavaRisingPluginTest {

    private ServerMock server;
    private LavaRisingPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LavaRisingPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lavarising.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("lavarising");
        friend.performCommand("lavarising");
        player.performCommand("lavarising start");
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
    void theLavaCatchesWhoStaysBelow() {
        Location high = player.getLocation().add(0, 10, 0);
        player.setLocation(high);
        server.getScheduler().performTicks(20 * 8);
        assertTrue(heard(player).contains("§6Player won Lava Rising!"));
        assertTrue(heard(friend).contains("§eFriend fell into the lava."));
        assertEquals(Material.AIR, high.clone().subtract(0, 10, 0).getBlock().getType());
    }

    @Test
    void theGlassIsSafe() {
        Block floor = player.getLocation().subtract(0, 1, 0).getBlock();
        assertFalse(game.allowsBlock(player, floor));
        assertTrue(game.allowsBlock(player, floor.getRelative(BlockFace.UP)));
        assertFalse(game.allowsBlock(player, floor.getRelative(50, 1, 0)));
    }
}
