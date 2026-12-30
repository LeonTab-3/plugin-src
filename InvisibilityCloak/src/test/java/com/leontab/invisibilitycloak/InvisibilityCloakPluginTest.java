package com.leontab.invisibilitycloak;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvisibilityCloakPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        InvisibilityCloakPlugin plugin = MockBukkit.load(InvisibilityCloakPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "invisibilitycloak.give", true);
        other = server.addPlayer("Other");
        player.performCommand("cloak");
        player.getInventory().setChestplate(player.getInventory().getItem(0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isSeen(boolean sneaking) {
        player.setSneaking(sneaking);
        server.getScheduler().performTicks(5);
        return other.canSee(player);
    }

    @Test
    void sneakingHides() {
        assertTrue(isSeen(false));
        assertFalse(isSeen(true));
        assertTrue(isSeen(false));
    }

    @Test
    void aHitShows() {
        assertFalse(isSeen(true));
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, other,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
        assertTrue(isSeen(true));
        player.getInventory().setChestplate(null);
        assertTrue(isSeen(true));
    }
}
