package org.example.invisarrow;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Snowball;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvisibleArrowsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        // The plugin itself is not loaded, because MockBukkit cannot hide entities
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyArrowsAreHidden() {
        assertTrue(InvisibleArrowsPlugin.isHidden(player.getWorld().spawn(player.getLocation(), Arrow.class)));
        assertFalse(InvisibleArrowsPlugin.isHidden(player.getWorld().spawn(player.getLocation(), Snowball.class)));
        assertFalse(InvisibleArrowsPlugin.isHidden(player));
    }
}
