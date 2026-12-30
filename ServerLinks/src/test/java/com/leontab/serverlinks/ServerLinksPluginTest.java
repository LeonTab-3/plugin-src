package com.leontab.serverlinks;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServerLinksPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ServerLinksPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyRealLinksAreShown() {
        assertTrue(ServerLinksPlugin.isLink("https://example.com/shop?x=1"));
        assertFalse(ServerLinksPlugin.isLink("example.com"));
        assertFalse(ServerLinksPlugin.isLink("https://"));
        assertFalse(ServerLinksPlugin.isLink("javascript:alert(1).x"));
    }

    @Test
    void theConsoleSeesThemToo() {
        assertTrue(server.dispatchCommand(server.getConsoleSender(), "links"));
        assertEquals("Discord - https://discord.gg/example", server.getConsoleSender().nextMessage());
        assertEquals("Website - https://example.com", server.getConsoleSender().nextMessage());
    }
}
