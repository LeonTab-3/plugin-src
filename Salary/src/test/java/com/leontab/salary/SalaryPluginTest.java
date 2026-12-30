package com.leontab.salary;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SalaryPluginTest {

    private ServerMock server;
    private SalaryPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SalaryPlugin.class);
        player = server.addPlayer("Player");
        plugin.getConfig().set("minutes", 3);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void play(int minutes) {
        for (int i = 0; i < minutes; i++) {
            player.setLocation(player.getLocation().add(1, 0, 0));
            plugin.everyMinute();
        }
    }

    @Test
    void onlyActiveMinutesCount() {
        play(2);
        plugin.everyMinute();
        plugin.everyMinute();
        assertNull(player.nextMessage());
        play(1);
        assertEquals("§aHere is your salary: 1 diamonds.", player.nextMessage());
    }

    @Test
    void groupsEarnMore() {
        player.addAttachment(plugin, "salary.vip", true);
        play(3);
        assertEquals(3, Diamonds.count(player));
    }
}
