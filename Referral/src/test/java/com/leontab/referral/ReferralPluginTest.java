package com.leontab.referral;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReferralPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ReferralPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String name(PlayerMock who, String other) {
        while (who.nextMessage() != null) {
            // Only the answer counts
        }
        who.performCommand("referral " + other);
        return who.nextMessage();
    }

    @Test
    void bothGetAPresent() {
        assertEquals("§aThank you! Both of you get a present.", name(player, "friend"));
        assertTrue(player.getInventory().contains(Material.IRON_INGOT, 16));
        assertTrue(friend.getInventory().contains(Material.DIAMOND, 2));
        assertEquals("§cYou already named somebody.", name(player, "friend"));
    }

    @Test
    void trickingDoesNotWork() {
        assertEquals("§cName another player who was here before.", name(player, "Player"));
        name(player, "Friend");
        assertEquals("§cYou invited this player yourself.", name(friend, "Player"));
    }
}
