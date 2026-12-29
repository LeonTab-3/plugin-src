package com.leontab.fastleaves;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.WorldMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** MockBukkit has no leaves that decay. That is tested by the player in .github/scripts/play.js. */
class FastLeavesPluginTest {

    private WorldMock world;

    @BeforeEach
    void setUp() {
        world = MockBukkit.mock().addSimpleWorld("world");
        world.loadChunk(0, 0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Set<Block> leavesAround(int x) {
        return FastLeavesPlugin.connected(world.getBlockAt(x, 60, 5), 6,
                block -> block.getType() == Material.OAK_LEAVES);
    }

    @Test
    void findsLeavesUpToSixBlocksAway() {
        for (int x = 2; x <= 10; x++) {
            world.getBlockAt(x, 60, 5).setType(Material.OAK_LEAVES);
        }
        Set<Block> found = leavesAround(1);
        assertEquals(6, found.size());
        assertTrue(found.contains(world.getBlockAt(7, 60, 5)));
    }

    @Test
    void doesNotJumpOverGaps() {
        world.getBlockAt(3, 60, 5).setType(Material.OAK_LEAVES);
        assertTrue(leavesAround(1).isEmpty());
    }
}
