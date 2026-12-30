package com.leontab.domination;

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

class DominationPluginTest {

    private ServerMock server;
    private DominationPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DominationPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "domination.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("domination");
        friend.performCommand("domination");
        player.performCommand("domination start");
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

    private void stand(PlayerMock who, int zone) {
        who.setLocation(game.zone(zone).getLocation().clone().add(0.5, 1, 0.5));
        server.getScheduler().performTicks(20);
    }

    /** Without the points above the hotbar. */
    private List<String> news() {
        return heard(friend).stream().filter(text -> text.contains(" took ")).toList();
    }

    @Test
    void placesAreTaken() {
        stand(player, 0);
        assertEquals(List.of("§cRed took place 1."), news());
        assertEquals(Material.RED_CONCRETE, game.zone(0).getType());
        stand(friend, 0); // Both are there
        assertEquals(List.of(), news());
        stand(player, 1);
        assertEquals(List.of("§9Blue took place 1.", "§cRed took place 2."), news());
    }

    @Test
    void holdingWins() {
        stand(player, 0);
        stand(player, 1);
        server.getScheduler().performTicks(20 * 110);
        assertTrue(heard(friend).contains("§6Player won Domination!"));
    }
}
