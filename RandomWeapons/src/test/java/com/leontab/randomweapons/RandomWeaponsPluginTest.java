package com.leontab.randomweapons;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomWeaponsPluginTest {

    private ServerMock server;
    private RandomWeaponsPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RandomWeaponsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "randomweapons.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("randomweapons");
        friend.performCommand("randomweapons");
        player.performCommand("randomweapons start");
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
    void weaponsChange() {
        Set<Material> seen = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            game.newWeapon(player);
            seen.add(player.getInventory().getItem(0).getType());
        }
        assertTrue(seen.size() > 10);
        game.died(friend, player);
        assertEquals(List.of("§cPlayer killed Friend.", "§a1 of 10 points."), heard(player));
    }

    @Test
    void tenKillsWin() {
        for (int i = 0; i < 10; i++) {
            assertTrue(game.isRunning());
            game.died(friend, player);
        }
        assertFalse(game.isRunning());
        assertTrue(heard(friend).contains("§6Player won Random Weapons!"));
    }
}
