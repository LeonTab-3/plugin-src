package com.leontab.birthdays;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BirthdaysPluginTest {

    private ServerMock server;
    private BirthdaysPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BirthdaysPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void daysAreCounted() {
        assertEquals(0, BirthdaysPlugin.daysUntil("12-24", LocalDate.of(2026, 12, 24)));
        assertEquals(1, BirthdaysPlugin.daysUntil("01-01", LocalDate.of(2026, 12, 31)));
        assertEquals(364, BirthdaysPlugin.daysUntil("12-23", LocalDate.of(2026, 12, 24)));
        assertEquals(1, BirthdaysPlugin.daysUntil("02-29", LocalDate.of(2027, 2, 28)));
        assertEquals(1, BirthdaysPlugin.daysUntil("02-29", LocalDate.of(2028, 2, 28)));
    }

    @Test
    void onePresentAYear() {
        player.performCommand("birthday 30 2");
        assertEquals("§cThis day does not exist.", player.nextMessage());
        player.performCommand("birthday 5 3");
        assertTrue(player.nextMessage().startsWith("§aSaved!"));
        player.performCommand("birthday 6 3");
        assertEquals("§cYou already told your birthday.", player.nextMessage());
        plugin.celebrate(player, LocalDate.of(2040, 3, 4));
        assertNull(player.nextMessage());
        plugin.celebrate(player, LocalDate.of(2040, 3, 5));
        assertEquals("§dHappy birthday, Player!", player.nextMessage());
        plugin.celebrate(player, LocalDate.of(2040, 3, 5));
        assertNull(player.nextMessage());
        assertTrue(player.getInventory().contains(Material.CAKE));
    }
}
