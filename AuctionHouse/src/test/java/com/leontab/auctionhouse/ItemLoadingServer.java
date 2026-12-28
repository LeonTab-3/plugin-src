package com.leontab.auctionhouse;

import be.seeseemelk.mockbukkit.MockUnsafeValues;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.inventory.ItemFactoryMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/** MockBukkit can save items to a file but not load them again. This adds the missing parts. */
class ItemLoadingServer extends ServerMock {

    private static final MockUnsafeValues UNSAFE = new MockUnsafeValues() {
        @Override
        public Material getMaterial(String material, int version) {
            return Material.getMaterial(material);
        }
    };
    private static final ItemFactoryMock ITEM_FACTORY = new ItemFactoryMock() {
        @Override
        public ItemStack ensureServerConversions(ItemStack item) {
            return item;
        }
    };

    @Override
    public ItemFactoryMock getItemFactory() {
        return ITEM_FACTORY;
    }

    @Override
    public MockUnsafeValues getUnsafe() {
        return UNSAFE;
    }
}
