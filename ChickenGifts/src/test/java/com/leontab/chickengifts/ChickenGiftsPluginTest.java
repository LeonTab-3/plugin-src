package com.leontab.chickengifts;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChickenGiftsPluginTest {

    private ServerMock server;
    private ChickenGiftsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChickenGiftsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Material lay(EntityType type) {
        Entity animal = player.getWorld().spawnEntity(player.getLocation(), type);
        Item egg = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.EGG));
        server.getPluginManager().callEvent(new EntityDropItemEvent(animal, egg));
        return egg.getItemStack().getType();
    }

    @Test
    void theChanceDecides() {
        plugin.getConfig().set("chance", 0);
        assertEquals(Material.EGG, lay(EntityType.CHICKEN));
        plugin.getConfig().set("chance", 100);
        assertNotEquals(Material.EGG, lay(EntityType.CHICKEN));
        assertEquals(Material.EGG, lay(EntityType.COW));
    }
}
