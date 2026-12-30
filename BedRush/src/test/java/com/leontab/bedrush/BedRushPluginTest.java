package com.leontab.bedrush;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BedRushPluginTest {

    private ServerMock server;
    private BedRushPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BedRushPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "bedrush.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("bedrush");
        friend.performCommand("bedrush");
        player.performCommand("bedrush start");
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
    void withoutABedYouAreOut() {
        game.fell(friend);
        assertTrue(game.isRunning());
        assertFalse(game.allowsBlock(friend, game.bed(1)));
        assertTrue(game.allowsBlock(player, game.bed(1)));
        assertTrue(heard(friend).contains("§cPlayer destroyed the bed of blue!"));
        game.fell(player);
        assertTrue(game.isRunning());
        game.fell(friend);
        assertTrue(heard(friend).contains("§6Player won Bed Rush!"));
    }

    @Test
    void theIslandsStay() {
        assertFalse(game.allowsBlock(player, game.sky().add(0, -1, 0).getBlock()));
        assertTrue(game.allowsBlock(player, game.bed(1).getRelative(BlockFace.UP)));
        assertFalse(game.allowsBlock(player, game.bed(0)));
    }
}
