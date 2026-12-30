package com.leontab.shrinkingborder;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.WorldBorder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShrinkingBorderPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ShrinkingBorderPlugin plugin = MockBukkit.load(ShrinkingBorderPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "shrinkingborder.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOldBorderComesBack() {
        WorldBorder border = player.getWorld().getWorldBorder();
        double before = border.getSize();
        player.performCommand("shrinkborder 500 50 10");
        assertEquals("§cThe border shrinks from 500 to 50 blocks in 10 minutes!", player.nextMessage());
        server.getScheduler().performTicks(6000);
        assertEquals("§cHalf of the time is over.", player.nextMessage());
        player.performCommand("shrinkborder stop");
        assertEquals("§eThe border is like before.", player.nextMessage());
        assertEquals(before, border.getSize());
        server.getScheduler().performTicks(6000);
        assertNull(player.nextMessage());
    }

    @Test
    void wrongNumbersAreExplained() {
        player.performCommand("shrinkborder 50 500 10");
        assertTrue(player.nextMessage().startsWith("§cThe second number"));
        player.performCommand("shrinkborder stop");
        assertEquals("§cNo border shrinks.", player.nextMessage());
    }
}
