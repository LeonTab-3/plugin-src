package com.leontab.auctionhouse;

import be.seeseemelk.mockbukkit.MockUnsafeValues;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.inventory.ItemFactoryMock;
import be.seeseemelk.mockbukkit.inventory.meta.ItemMetaMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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

        // On a real server, an empty meta equals no meta, so it is not saved
        @Override
        public boolean equals(ItemMeta first, ItemMeta second) {
            return super.equals(first, second) || second == null && new ItemMetaMock().equals(first);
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
