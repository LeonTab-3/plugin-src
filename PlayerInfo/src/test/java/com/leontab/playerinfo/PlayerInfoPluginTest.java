package com.leontab.playerinfo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerInfoPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PlayerInfoPlugin plugin = MockBukkit.load(PlayerInfoPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "playerinfo.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theDetailsAreRight() {
        PlayerMock bob = server.addPlayer("Bob");
        bob.setHealth(7.5);
        bob.setLevel(3);
        bob.teleport(new Location(bob.getWorld(), 10.5, 64, -20.5));
        player.performCommand("whois bob");
        StringBuilder text = new StringBuilder();
        for (String line = player.nextMessage(); line != null; line = player.nextMessage()) {
            text.append(ChatColor.stripColor(line)).append('\n');
        }
        assertTrue(text.toString().contains("Health: 7.5 of 20.0"));
        assertTrue(text.toString().contains("Place: 10, 64, -21"));
        assertTrue(text.toString().contains("Level: 3"));
        assertTrue(text.toString().contains("Effects: none"));
    }

    @Test
    void effectsAreListed() {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1));
        player.performCommand("whois Player");
        String last = null;
        for (String line = player.nextMessage(); line != null; line = player.nextMessage()) {
            last = line;
        }
        assertEquals("§eEffects: §fspeed 2", last);
        player.performCommand("whois Nobody");
        assertEquals("§cNobody is not online.", player.nextMessage());
    }
}
