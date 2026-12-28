package com.leontab.announcer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class AnnouncerPluginTest {

    private static final int INTERVAL = 10 * 1200;

    private ServerMock server;
    private AnnouncerPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AnnouncerPlugin.class);
        player = server.addPlayer("Player");
        while (player.nextMessage() != null) {
            // Only the messages of the tests count
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void messagesTakeTurns() {
        server.getScheduler().performTicks(INTERVAL - 1);
        assertNull(player.nextMessage());
        server.getScheduler().performTicks(1);
        assertEquals("§6[Info] §fWelcome to the server! Be nice to each other.", player.nextMessage());
        server.getScheduler().performTicks(INTERVAL);
        assertTrue(player.nextMessage().contains("Tip"));
        server.getScheduler().performTicks(INTERVAL);
        assertTrue(player.nextMessage().contains("Welcome"));
    }

    @Test
    void reloadReadsTheNewMessages() throws IOException {
        Files.writeString(new File(plugin.getDataFolder(), "config.yml").toPath(),
                "interval-minutes: 1\nprefix: ''\nmessages: ['New']\n");
        player.setOp(true);
        player.performCommand("announce reload");
        player.nextMessage();
        server.getScheduler().performTicks(1200);
        assertEquals("New", player.nextMessage());
        assertNull(player.nextMessage());
    }

    @Test
    void onlyOpsAnnounce() {
        PlayerMock admin = server.addPlayer("Admin");
        admin.performCommand("announce no");
        while (player.nextMessage() != null) {
            // The join message
        }
        admin.setOp(true);
        admin.performCommand("announce &aHello all");
        assertEquals("§6[Info] §f§aHello all", player.nextMessage());
    }
}
