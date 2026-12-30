package com.leontab.party;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartyPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PartyPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Buddy");
        player.performCommand("party invite Buddy");
        player.nextMessage();
        friend.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isHitCancelled() {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, friend,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 4);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void membersDoNotHurtEachOther() {
        assertFalse(isHitCancelled());
        friend.performCommand("party join Player");
        assertEquals("§9[Party] §fBuddy joined.", player.nextMessage());
        assertTrue(isHitCancelled());
        player.performCommand("pc Hello");
        friend.nextMessage();
        assertEquals("§9[Party] §fPlayer: Hello", friend.nextMessage());
        friend.performCommand("party leave");
        assertFalse(isHitCancelled());
    }

    @Test
    void youNeedAnInvitation() {
        PlayerMock stranger = server.addPlayer();
        stranger.performCommand("party join Player");
        assertEquals("§cThis player did not invite you.", stranger.nextMessage());
        stranger.performCommand("pc Hello");
        assertEquals("§cYou are in no party.", stranger.nextMessage());
    }
}
