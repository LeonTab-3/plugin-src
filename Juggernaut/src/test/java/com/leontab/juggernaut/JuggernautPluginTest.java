package com.leontab.juggernaut;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JuggernautPluginTest {

    private ServerMock server;
    private JuggernautPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(JuggernautPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "juggernaut.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("juggernaut");
        friend.performCommand("juggernaut");
        player.performCommand("juggernaut start");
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

    private PlayerMock strong() {
        return player.equals(game.juggernaut) ? player : friend;
    }

    @Test
    void theKillerIsTheNextOne() {
        PlayerMock strong = strong();
        PlayerMock weak = strong == player ? friend : player;
        assertTrue(strong.getInventory().contains(Material.DIAMOND_SWORD));
        game.died(strong, weak);
        assertEquals(weak, game.juggernaut);
        assertTrue(weak.getInventory().contains(Material.DIAMOND_SWORD));
        assertFalse(strong.getInventory().contains(Material.DIAMOND_SWORD));
        assertEquals(2, game.points.get(weak));
    }

    @Test
    void tenPointsWin() {
        PlayerMock strong = strong();
        PlayerMock weak = strong == player ? friend : player;
        for (int i = 0; i < 10; i++) {
            game.died(weak, strong);
        }
        assertFalse(game.isRunning());
        assertFalse(strong.isGlowing());
    }
}
