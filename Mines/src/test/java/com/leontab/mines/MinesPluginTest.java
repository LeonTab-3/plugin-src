package com.leontab.mines;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MinesPluginTest {

    private ServerMock server;
    private MinesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MinesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "mines.manage", true);
        player.setLocation(new Location(player.getWorld(), 0.5, 60, 0.5));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block at(int x, int y, int z) {
        return player.getWorld().getBlockAt(x, y, z);
    }

    private boolean isFull() {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (at(x, 59, z).getType().isAir() || at(x, 58, z).getType().isAir()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Test
    void createsAMineBelowThePlayer() {
        player.performCommand("mine create ores 1 2");
        assertTrue(isFull());
        assertTrue(at(2, 59, 0).getType().isAir());
        assertTrue(at(0, 60, 0).getType().isAir());
        assertTrue(at(0, 57, 0).getType().isAir());
    }

    @Test
    void fillsItselfWhenItIsNearlyEmpty() {
        player.performCommand("mine create ores 1 2");
        int broken = 0;
        for (int y = 59; y >= 58; y--) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1 && broken < 12; z++) {
                    player.simulateBlockBreak(at(x, y, z));
                    broken++;
                }
            }
        }
        server.getScheduler().performOneTick();
        assertFalse(isFull()); // 6 of 18 are more than 30 percent
        player.simulateBlockBreak(at(1, 58, 1));
        server.getScheduler().performOneTick();
        assertTrue(isFull());
    }

    @Test
    void fillsItselfAfterTheTimeAndSavesThePlayers() {
        player.performCommand("mine create ores 1 2");
        at(0, 59, 0).setType(Material.AIR);
        at(0, 58, 0).setType(Material.AIR);
        player.setLocation(new Location(player.getWorld(), 0.5, 58, 0.5));
        server.getScheduler().performTicks(15 * 60 * 20L);
        assertTrue(isFull());
        assertEquals(60, player.getLocation().getY());
    }

    @Test
    void refusesWrongMines() {
        player.performCommand("mine create ores 1 2");
        player.performCommand("mine create ores 1 2");
        player.performCommand("mine create other 1 2");
        player.setLocation(new Location(player.getWorld(), 50, 60, 0));
        player.performCommand("mine create huge 500 2");
        player.performCommand("mine create a.b 1 2");
        assertEquals(Set.of("ores"), plugin.getMines().keySet());
    }

    @Test
    void deletedMinesAreNotFilledAnymore() {
        player.performCommand("mine create ores 1 2");
        player.performCommand("mine delete ores");
        at(0, 59, 0).setType(Material.AIR);
        server.getScheduler().performTicks(15 * 60 * 20L);
        assertFalse(isFull());
    }

    @Test
    void minesAreSaved() {
        player.performCommand("mine create ores 1 2");
        Mine mine = plugin.getMines().get("ores");
        plugin.getMines().clear();
        plugin.onEnable();
        assertEquals(mine, plugin.getMines().get("ores"));
    }

    @Test
    void keepsADamagedFile() throws IOException {
        Files.writeString(new File(plugin.getDataFolder(), "mines.yml").toPath(), "a: [broken");
        plugin.onEnable();
        assertEquals(1, plugin.getDataFolder().list((folder, name) -> name.startsWith("mines.yml.broken-")).length);
    }
}
