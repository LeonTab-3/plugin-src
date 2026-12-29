package com.leontab.halfslabs;

import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** MockBukkit does not know where players look. Breaking is tested by the player in .github/scripts/play.js. */
class HalfSlabsPluginTest {

    @Test
    void sidesDependOnTheHeight() {
        assertTrue(HalfSlabsPlugin.isUpperHalf(BlockFace.NORTH, 0.7));
        assertFalse(HalfSlabsPlugin.isUpperHalf(BlockFace.NORTH, 0.3));
    }

    @Test
    void topAndBottomAreClear() {
        assertTrue(HalfSlabsPlugin.isUpperHalf(BlockFace.UP, 1));
        assertFalse(HalfSlabsPlugin.isUpperHalf(BlockFace.DOWN, 0));
    }
}
