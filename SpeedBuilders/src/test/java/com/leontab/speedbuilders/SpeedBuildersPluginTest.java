package com.leontab.speedbuilders;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SpeedBuildersPluginTest {

    private ServerMock server;
    private SpeedBuildersPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SpeedBuildersPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "speedbuilders.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("speedbuilders");
        friend.performCommand("speedbuilders");
        player.performCommand("speedbuilders start");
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

    private void build(PlayerMock who, int field, Material type) {
        Block first = who.getLocation().getBlock();
        first.getWorld().getBlockAt(first.getX() - 2 + field % 5, first.getY(), first.getZ() + 2 + field / 5)
                .setType(type);
    }

    @Test
    void theWorstIsOut() {
        assertEquals(6, Stream.of(game.pattern).filter(type -> type != Material.AIR).count());
        server.getScheduler().performTicks(6 * 20);
        assertTrue(heard(player).contains("§aBuild it!"));
        assertEquals(6, game.mistakes(player));
        for (int field = 0; field < 25; field++) {
            build(player, field, game.pattern[field]);
        }
        assertEquals(0, game.mistakes(player));
        assertEquals(6, game.mistakes(friend));
        game.judge();
        assertTrue(heard(player).containsAll(List.of("§bMistakes: 0", "§6Player won Speed Builders!")));
    }

    @Test
    void equalPlayersStay() {
        game.judge();
        assertTrue(game.isRunning());
    }
}
