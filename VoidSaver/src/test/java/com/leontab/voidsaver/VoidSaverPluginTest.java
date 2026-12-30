package com.leontab.voidsaver;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VoidSaverPluginTest {

    private ServerMock server;
    private VoidSaverPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(VoidSaverPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "voidsaver.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isSaved(double y) {
        player.setLocation(new Location(player.getWorld(), 300, y, 300));
        EntityDamageEvent event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.VOID, 4);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void fallingPlayersComeBack() {
        assertTrue(isSaved(-100));
        assertNotEquals(300, player.getLocation().getBlockX());
        assertFalse(isSaved(50));
    }

    @Test
    void theFallCanHurt() {
        plugin.getConfig().set("damage-hearts", 3);
        player.setHealth(10);
        isSaved(-100);
        assertEquals(4, player.getHealth());
        isSaved(-100);
        assertEquals(1, player.getHealth());
    }
}
