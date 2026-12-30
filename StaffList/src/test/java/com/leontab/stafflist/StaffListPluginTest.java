package com.leontab.stafflist;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaffListPluginTest {

    private ServerMock server;
    private StaffListPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StaffListPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "stafflist.member", true);
        friend = server.addPlayer("Friend");
        player.setOp(false);
        friend.setOp(false);
        player.addAttachment(plugin, "stafflist.member", false);
        friend.addAttachment(plugin, "stafflist.member", false);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void rolesAreShown() {
        player.performCommand("staff");
        assertEquals("§6No team member is online.", player.nextMessage());
        player.setOp(true);
        friend.setOp(true);
        friend.addAttachment(plugin, "stafflist.role.admin", true);
        player.performCommand("staff");
        assertEquals("§6The team that is online:", player.nextMessage());
        assertEquals("§eadmin: §fFriend", player.nextMessage());
        assertEquals("§eteam: §fPlayer", player.nextMessage());
    }

    @Test
    void vanishedMembersAreLeftOut() {
        friend.setOp(true);
        player.hidePlayer(plugin, friend);
        player.performCommand("staff");
        assertEquals("§6No team member is online.", player.nextMessage());
    }
}
