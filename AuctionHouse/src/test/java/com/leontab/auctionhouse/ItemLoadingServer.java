package com.leontab.auctionhouse;

import be.seeseemelk.mockbukkit.MockUnsafeValues;
import be.seeseemelk.mockbukkit.ServerMock;
import org.bukkit.Material;

/** MockBukkit can save items to a file but not load them again. This adds the missing part. */
class ItemLoadingServer extends ServerMock {

    private static final MockUnsafeValues UNSAFE = new MockUnsafeValues() {
        @Override
        public Material getMaterial(String material, int version) {
            return Material.getMaterial(material);
        }
    };

    @Override
    public MockUnsafeValues getUnsafe() {
        return UNSAFE;
    }
}
