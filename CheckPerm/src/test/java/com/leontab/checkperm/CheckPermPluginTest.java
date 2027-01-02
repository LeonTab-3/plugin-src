package com.leontab.checkperm;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.command.Command;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CheckPermPluginTest {

    private ServerMock server;
    private CheckPermPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CheckPermPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "checkperm.use", true);
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itExplainsTheReason() {
        friend.addAttachment(plugin, "some.right", true);
        player.performCommand("checkperm Friend some.right");
        assertEquals("§aFriend has some.right.", player.nextMessage());
        assertEquals("§7The plugin CheckPerm set it to true.", player.nextMessage());
        server.getPluginManager().addPermission(new Permission("fly.high", "Fly very high", PermissionDefault.FALSE));
        player.performCommand("checkperm Friend fly.high");
        assertEquals("§cFriend does not have fly.high.", player.nextMessage());
        assertEquals("§7Nobody has it, if nothing else is set. It means: Fly very high", player.nextMessage());
        player.performCommand("checkperm Nobody fly.high");
        assertEquals("§cNobody is not online.", player.nextMessage());
    }

    @Test
    void permissionsAreCompleted() {
        server.getPluginManager().addPermission(new Permission("fly.high", PermissionDefault.TRUE));
        server.getPluginManager().addPermission(new Permission("fly.low", PermissionDefault.OP));
        Command command = plugin.getCommand("checkperm");
        assertEquals(List.of("fly.high", "fly.low"),
                plugin.onTabComplete(player, command, "checkperm", new String[]{"Friend", "FLY"}));
        assertNull(plugin.onTabComplete(player, command, "checkperm", new String[]{"Fri"}));
    }
}
