package com.leontab.reports;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportsPluginTest {

    private PlayerMock admin;
    private PlayerMock alice;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        ReportsPlugin plugin = MockBukkit.load(ReportsPlugin.class);
        admin = server.addPlayer("Admin");
        admin.addAttachment(plugin, "reports.view", true);
        alice = server.addPlayer("Alice");
        server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theTeamSeesAndClosesReports() {
        alice.performCommand("report bob broke my house");
        assertEquals("§cAlice reported Bob: §fbroke my house", admin.nextMessage());
        admin.performCommand("reports");
        String line = admin.nextMessage();
        assertTrue(line.startsWith("§61§f ") && line.endsWith("Alice reported Bob: broke my house"), line);
        admin.nextMessage();
        admin.performCommand("reports close 1");
        assertEquals("§aReport 1 is closed.", admin.nextMessage());
        admin.performCommand("reports");
        assertEquals("§aThere are no open reports.", admin.nextMessage());
    }

    @Test
    void tooManyReportsAreStopped() {
        alice.performCommand("report Bob spam");
        assertNotNull(admin.nextMessage());
        alice.performCommand("report Bob spam");
        assertNull(admin.nextMessage());
    }

    @Test
    void onlyOtherPlayersCanBeReported() {
        alice.performCommand("report Alice me");
        assertEquals("§cYou cannot report yourself.", alice.nextMessage());
        alice.performCommand("report Nobody x");
        assertEquals("§cThis player was never here.", alice.nextMessage());
        assertNull(admin.nextMessage());
    }

    @Test
    void wrongNumbersAreExplained() {
        admin.performCommand("reports close next");
        assertEquals("§cThere is no open report next.", admin.nextMessage());
    }
}
