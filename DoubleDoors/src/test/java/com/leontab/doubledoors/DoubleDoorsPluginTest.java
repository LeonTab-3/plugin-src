package com.leontab.doubledoors;

import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Door;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** MockBukkit has no doors. Opening them is tested by the player in .github/scripts/play.js. */
class DoubleDoorsPluginTest {

    @Test
    void hingesAreOnTheOutside() {
        assertEquals(BlockFace.EAST, DoubleDoorsPlugin.sideOfPartner(BlockFace.NORTH, Door.Hinge.LEFT));
        assertEquals(BlockFace.WEST, DoubleDoorsPlugin.sideOfPartner(BlockFace.SOUTH, Door.Hinge.LEFT));
        assertEquals(BlockFace.NORTH, DoubleDoorsPlugin.sideOfPartner(BlockFace.WEST, Door.Hinge.LEFT));
    }

    @Test
    void bothHalvesFindEachOther() {
        for (BlockFace facing : List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST)) {
            BlockFace right = DoubleDoorsPlugin.sideOfPartner(facing, Door.Hinge.LEFT);
            assertEquals(right.getOppositeFace(), DoubleDoorsPlugin.sideOfPartner(facing, Door.Hinge.RIGHT));
        }
    }
}
