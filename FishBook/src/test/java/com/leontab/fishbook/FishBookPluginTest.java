package com.leontab.fishbook;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FishBookPluginTest {

    private ServerMock server;
    private FishBookPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FishBookPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void recordsAreRemembered() {
        PlayerMock other = server.addPlayer("Other");
        plugin.remember(player, Material.COD, 70);
        assertEquals("§bA cod with 70 cm§a (your longest!)", player.nextMessage());
        assertEquals("§6Player caught the longest cod of the server: 70 cm!", player.nextMessage());
        other.nextMessage();
        plugin.remember(other, Material.COD, 65);
        assertEquals("§bA cod with 65 cm§a (your longest!)", other.nextMessage());
        assertNull(other.nextMessage());
        plugin.remember(player, Material.COD, 60);
        assertEquals("§bA cod with 60 cm", player.nextMessage());
        player.performCommand("fishbook top");
        player.nextMessage();
        assertEquals("§ecod: §f70 cm by Player", player.nextMessage());
    }

    @Test
    void emptyAlbumsSayIt() {
        player.performCommand("fishbook");
        assertEquals("§6Your longest fish:", player.nextMessage());
        for (int i = 0; i < 4; i++) {
            assertTrue(player.nextMessage().endsWith("§fnot caught yet"));
        }
        assertNull(player.nextMessage());
        assertFalse(player.performCommand("fishbook everything"));
    }
}
