package com.leontab.slotreserve;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerLoginEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static org.junit.jupiter.api.Assertions.*;

class SlotReservePluginTest {

    private ServerMock server;
    private SlotReservePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SlotReservePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private PlayerLoginEvent login(PlayerLoginEvent.Result result) throws Exception {
        PlayerLoginEvent event = new PlayerLoginEvent(player, "localhost", InetAddress.getLoopbackAddress());
        event.setResult(result);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void theLastSlotsStayFree() {
        assertTrue(plugin.hasRoom(17, 20));
        assertFalse(plugin.hasRoom(18, 20));
        plugin.getConfig().set("reserved", 0);
        assertTrue(plugin.hasRoom(19, 20));
    }

    @Test
    void theTeamAlwaysGetsIn() throws Exception {
        player.setOp(true);
        assertEquals(PlayerLoginEvent.Result.ALLOWED, login(PlayerLoginEvent.Result.KICK_FULL).getResult());
        assertEquals(PlayerLoginEvent.Result.KICK_BANNED, login(PlayerLoginEvent.Result.KICK_BANNED).getResult());
        player.setOp(false);
        player.addAttachment(plugin, "slotreserve.join", false);
        assertEquals(PlayerLoginEvent.Result.KICK_FULL, login(PlayerLoginEvent.Result.KICK_FULL).getResult());
        assertEquals(PlayerLoginEvent.Result.ALLOWED, login(PlayerLoginEvent.Result.ALLOWED).getResult());
    }
}
