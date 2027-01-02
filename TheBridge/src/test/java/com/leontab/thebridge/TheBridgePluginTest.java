package com.leontab.thebridge;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TheBridgePluginTest {

    private ServerMock server;
    private TheBridgePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TheBridgePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "thebridge.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("thebridge");
        friend.performCommand("thebridge");
        player.performCommand("thebridge start");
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

    private void jump(int x) {
        Location place = game.sky().add(x, -9, 0.5);
        player.setLocation(place);
        game.fell(player);
    }

    @Test
    void onlyTheOtherHoleCounts() {
        jump(-1);
        assertEquals(List.of(), heard(friend));
        jump(15);
        assertEquals(List.of(), heard(friend));
        jump(32);
        assertEquals(List.of("§6Player scored for red! 1:0"), heard(friend));
        for (int i = 0; i < 4; i++) {
            jump(32);
        }
        assertTrue(heard(friend).contains("§6Player won The Bridge!"));
    }

    @Test
    void theHolesStayOpen() {
        assertFalse(game.allowsBlock(player, game.sky().add(-1, 0, 0).getBlock()));
        assertTrue(game.allowsBlock(player, game.sky().add(15, 1, 2).getBlock()));
    }

    @Test
    void teamsStayTheSameWhenSomebodyLeaves() {
        game.end();
        PlayerMock third = server.addPlayer("Third");
        PlayerMock fourth = server.addPlayer("Fourth");
        for (PlayerMock somebody : new PlayerMock[]{player, friend, third, fourth}) {
            somebody.getInventory().clear();
            somebody.performCommand("thebridge");
        }
        player.performCommand("thebridge start");
        assertEquals(1, game.teamOf(fourth));
        friend.disconnect();
        assertEquals(0, game.teamOf(third));
        assertEquals(1, game.teamOf(fourth));
        assertTrue(game.isRunning());
        fourth.disconnect();
        assertFalse(game.isRunning());
    }
}
