package com.leontab.murdermystery;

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

class MurderMysteryPluginTest {

    private ServerMock server;
    private MurderMysteryPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;
    private PlayerMock third;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MurderMysteryPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "murder.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("murder");
        friend.performCommand("murder");
        player.performCommand("murder start");
        game = plugin.game;
        heard(player);
        heard(friend);
        third = server.addPlayer("Third");
        player.performCommand("murder");
        player.performCommand("murder");
        third.performCommand("murder");
        player.performCommand("murder start");
        game.murderer = player;
        game.detective = friend;
        heard(player);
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
    void theMurdererWinsAlone() {
        game.kill(third, player);
        assertTrue(game.isRunning());
        game.kill(friend, player);
        assertTrue(heard(player).contains("§6Player won Murder Mystery!"));
    }

    @Test
    void theDetectiveSavesAll() {
        game.kill(player, friend);
        assertTrue(heard(player).contains("§6Friend and Third won Murder Mystery!"));
    }

    @Test
    void mistakesAreDeadly() {
        game.kill(third, friend);
        assertTrue(heard(player).contains("§eFriend shot an innocent player and is out."));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
    }
}
