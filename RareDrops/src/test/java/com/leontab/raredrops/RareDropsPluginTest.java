package com.leontab.raredrops;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RareDropsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(RareDropsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theListShowsEverything() {
        player.performCommand("raredrops");
        assertEquals("§dRare drops:", player.nextMessage());
        List<String> lines = new ArrayList<>();
        for (String line = player.nextMessage(); line != null; line = player.nextMessage()) {
            lines.add(line);
        }
        assertEquals(10, lines.size());
        assertTrue(lines.contains("§ewitch: §f2 golden apple§7, 2.0%"));
    }

    @Test
    void onlyPlayersGetThem() {
        Zombie zombie = player.getWorld().spawn(player.getLocation(), Zombie.class);
        List<ItemStack> drops = new ArrayList<>();
        server.getPluginManager().callEvent(new EntityDeathEvent(zombie, drops));
        assertTrue(drops.isEmpty());
        assertNull(player.nextMessage());
    }
}
