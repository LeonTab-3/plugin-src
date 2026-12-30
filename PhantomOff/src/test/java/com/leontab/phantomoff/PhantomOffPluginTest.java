package com.leontab.phantomoff;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityTargetEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhantomOffPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PhantomOffPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodyDecides() {
        player.performCommand("phantoms");
        assertEquals("§eThe attack of phantoms is off.", player.nextMessage());
        player.performCommand("phantoms");
        assertEquals("§aThe attack of phantoms is on.", player.nextMessage());
    }

    @Test
    void otherMonstersStillAttack() {
        player.performCommand("phantoms");
        Entity zombie = player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        EntityTargetEvent event = new EntityTargetEvent(zombie, player, EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }
}
