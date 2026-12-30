package com.leontab.inviteonly;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerLoginEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InviteOnlyPluginTest {

    private ServerMock server;
    private InviteOnlyPlugin plugin;
    private PlayerMock player;
    private PlayerMock admin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(InviteOnlyPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "inviteonly.invite", true);
        admin = server.addPlayer("Admin");
        admin.addAttachment(plugin, "inviteonly.manage", true);
        admin.addAttachment(plugin, "inviteonly.invite", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canJoin(String name) {
        PlayerLoginEvent event = new PlayerLoginEvent(new PlayerMock(server, name), "localhost",
                InetAddress.getLoopbackAddress());
        server.getPluginManager().callEvent(event);
        return event.getResult() == PlayerLoginEvent.Result.ALLOWED;
    }

    @Test
    void strangersNeedAnInvitation() {
        assertTrue(canJoin("Friend"));
        admin.performCommand("inviteonly on");
        assertFalse(canJoin("Friend"));
        player.performCommand("invite friend");
        assertTrue(canJoin("Friend"));
        assertFalse(canJoin("Stranger"));
    }

    @Test
    void invitationsAreLimited() {
        for (String name : List.of("one", "two", "three", "four")) {
            player.performCommand("invite " + name);
        }
        admin.performCommand("inviteonly on");
        assertTrue(canJoin("three"));
        assertFalse(canJoin("four"));
        admin.performCommand("invite four");
        assertTrue(canJoin("four"));
    }
}
