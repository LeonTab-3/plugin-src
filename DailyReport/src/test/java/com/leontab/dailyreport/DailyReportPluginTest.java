package com.leontab.dailyreport;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DailyReportPluginTest {

    private ServerMock server;
    private DailyReportPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DailyReportPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "dailyreport.see", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyDayGetsALine() throws Exception {
        PlayerMock friend = server.addPlayer("Friend");
        friend.simulateBlockBreak(friend.getWorld().getBlockAt(5, 3, 5));
        plugin.check(LocalDate.now());
        File file = new File(plugin.getDataFolder(), "reports.csv");
        assertFalse(file.exists());
        plugin.check(LocalDate.now().plusDays(1));
        plugin.check(LocalDate.now().plusDays(2));
        List<String> lines = Files.readAllLines(file.toPath());
        assertEquals("day,players,new,most-online,messages,deaths,blocks-broken,blocks-placed", lines.get(0));
        assertTrue(lines.get(1).startsWith(LocalDate.now() + ","), lines.get(1));
        assertTrue(lines.get(1).endsWith(",2,0,0,1,0"), lines.get(1));
        assertEquals(LocalDate.now().plusDays(1) + ",2,0,2,0,0,0,0", lines.get(2));
    }

    @Test
    void theCommandShowsToday() {
        player.performCommand("dailyreport");
        assertEquals("§6Today until now:", player.nextMessage());
        assertEquals("§eplayers: 1", player.nextMessage());
        player.nextMessage();
        assertEquals("§emost online: 1", player.nextMessage());
    }
}
