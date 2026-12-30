package com.leontab.nextplayer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NextPlayerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock anna;
    private PlayerMock ben;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        NextPlayerPlugin plugin = MockBukkit.load(NextPlayerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "nextplayer.use", true);
        player.addAttachment(plugin, "nextplayer.hidden", true);
        ben = server.addPlayer("Ben");
        anna = server.addPlayer("anna");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String next() {
        player.performCommand("nextplayer");
        return player.nextMessage();
    }

    @Test
    void everybodyIsVisited() {
        Location place = player.getLocation();
        ben.setLocation(place.clone().add(50, 0, 0));
        assertEquals("§bYou are watching anna.", next());
        assertEquals("§bYou are watching Ben.", next());
        assertEquals(GameMode.SPECTATOR, player.getGameMode());
        assertEquals(ben.getLocation(), player.getLocation());
        assertEquals("§bYou are watching anna.", next());
        player.performCommand("nextplayer stop");
        assertEquals("§aYou are back.", player.nextMessage());
        assertEquals(place, player.getLocation());
        assertEquals(GameMode.SURVIVAL, player.getGameMode());
    }

    @Test
    void whoLeftIsSkipped() {
        next();
        anna.disconnect();
        ben.disconnect();
        while (player.nextMessage() != null) {
            // The messages about leaving do not matter
        }
        assertEquals("§cThere is nobody else to watch.", next());
    }
}
