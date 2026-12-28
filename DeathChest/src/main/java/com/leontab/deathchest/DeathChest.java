package com.leontab.deathchest;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

/** One chest of a dead player. The items are kept here, the block in the world is only the door to them. */
class DeathChest implements InventoryHolder {

    final BlockKey position;
    final UUID owner;
    final String ownerName;
    final long createdAt;
    private Inventory inventory;

    DeathChest(BlockKey position, UUID owner, String ownerName, long createdAt) {
        this.position = position;
        this.owner = owner;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
    }

    void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
