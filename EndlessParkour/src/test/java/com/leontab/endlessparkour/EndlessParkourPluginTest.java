package com.leontab.endlessparkour;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class EndlessParkourPluginTest {

    private ServerMock server;
    private EndlessParkourPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EndlessParkourPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theWayGrows() {
        Location before = player.getLocation();
        player.performCommand("endlessparkour");
        EndlessParkourPlugin.Run run = plugin.runs.get(player.getUniqueId());
        Block first = run.blocks.peekFirst();
        for (int i = 0; i < 20; i++) {
            Block target = run.blocks.peekLast();
            plugin.check(player, run, target.getLocation().clone().add(0.5, 1, 0.5));
            assertEquals(i + 1, run.jumps);
            assertTrue(run.blocks.size() <= 3);
        }
        assertEquals(Material.AIR, first.getType());
        Block last = run.blocks.peekLast();
        player.nextMessage();
        plugin.check(player, run, last.getLocation().clone().add(0, -20, 0));
        server.getScheduler().performOneTick();
        assertEquals("§aYou made 20 jumps.", player.nextMessage());
        assertEquals("§6This is your new record!", player.nextMessage());
        assertEquals(Material.AIR, last.getType());
        assertEquals(before, player.getLocation());
    }

    @Test
    void everyJumpIsPossible() {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        for (int seed = 0; seed < 300; seed++) {
            Block next = EndlessParkourPlugin.next(block, 50, new Random(seed));
            int far = next.getZ();
            assertTrue(far >= 2 && far <= 4);
            assertTrue(next.getY() <= 51);
            assertTrue(next.getY() < 51 || far <= 3);
        }
    }

    @Test
    void aCommandCanTakeYouHome() {
        player.performCommand("endlessparkour");
        Block last = plugin.runs.get(player.getUniqueId()).blocks.peekLast();
        Location home = new Location(player.getWorld(), 500, 5, 500);
        player.teleport(home);
        assertTrue(plugin.runs.isEmpty());
        assertEquals(Material.AIR, last.getType());
        server.getScheduler().performTicks(20);
        assertEquals(home, player.getLocation());
    }
}
