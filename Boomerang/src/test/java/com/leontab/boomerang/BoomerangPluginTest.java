package com.leontab.boomerang;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoomerangPluginTest {

    private ServerMock server;
    private BoomerangPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BoomerangPlugin.class);
        player = server.addPlayer("Player");
        player.setLocation(new Location(player.getWorld(), 0, 60, 0));
        player.getInventory().setItemInMainHand(plugin.createItem());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    private List<Item> items() {
        return List.copyOf(player.getWorld().getEntitiesByClass(Item.class));
    }

    @Test
    void onlyOneFliesAtATimeAndItIsNeverLost() {
        click();
        click();
        assertTrue(plugin.isFlying(player));
        assertEquals(1, items().size());
        assertEquals(plugin.createItem(), player.getInventory().getItemInMainHand());
        server.getScheduler().performTicks(120);
        assertFalse(plugin.isFlying(player));
        assertTrue(items().isEmpty());
        assertEquals(plugin.createItem(), player.getInventory().getItemInMainHand());
    }

    @Test
    void normalItemsDoNotFly() {
        player.getInventory().setItemInMainHand(new ItemStack(Material.WARPED_FUNGUS_ON_A_STICK));
        click();
        assertFalse(plugin.isFlying(player));
    }

    @Test
    void hoppersCannotGetIt() {
        click();
        InventoryPickupItemEvent event = new InventoryPickupItemEvent(server.createInventory(null, 9), items().get(0));
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void itDisappearsWithThePlayer() {
        click();
        player.disconnect();
        assertTrue(items().isEmpty());
    }
}
