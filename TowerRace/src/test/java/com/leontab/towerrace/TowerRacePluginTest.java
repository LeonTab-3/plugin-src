package com.leontab.towerrace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TowerRacePluginTest {

    private ServerMock server;
    private TowerRacePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TowerRacePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "towerrace.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("towerrace");
        friend.performCommand("towerrace");
        player.performCommand("towerrace start");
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
    void theTopWins() {
        Location high = player.getLocation().add(0, 30, 0);
        player.setLocation(high);
        server.getScheduler().performTicks(20);
        assertTrue(game.isRunning());
        high.clone().subtract(0, 1, 0).getBlock().setType(Material.OAK_PLANKS);
        server.getScheduler().performTicks(20);
        assertTrue(heard(friend).contains("§6Player won Tower Race!"));
    }

    @Test
    void everybodyBuildsAtTheOwnTower() {
        Block above = player.getLocation().getBlock();
        assertTrue(game.allowsBlock(player, above));
        assertFalse(game.allowsBlock(friend, above));
    }
}
