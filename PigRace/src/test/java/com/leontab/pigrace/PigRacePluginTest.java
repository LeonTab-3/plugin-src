package com.leontab.pigrace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Pig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PigRacePluginTest {

    private ServerMock server;
    private PigRacePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PigRacePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pigrace.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("pigrace");
        friend.performCommand("pigrace");
        player.performCommand("pigrace start");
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
    void theFinishLineIsGold() {
        Block line = game.sky().add(0, 0, 50).getBlock();
        assertEquals(Material.GOLD_BLOCK, line.getType());
        assertEquals(2, player.getWorld().getEntitiesByClass(Pig.class).size());
        game.end();
        assertEquals(Material.AIR, line.getType());
        assertEquals(0, player.getWorld().getEntitiesByClass(Pig.class).stream().filter(pig -> !pig.isDead())
                .count());
    }

    @Test
    void whoFallsGetsANewPig() {
        game.fell(player);
        assertEquals(2, player.getWorld().getEntitiesByClass(Pig.class).stream().filter(pig -> !pig.isDead())
                .count());
        assertInstanceOf(Pig.class, player.getVehicle());
    }
}
