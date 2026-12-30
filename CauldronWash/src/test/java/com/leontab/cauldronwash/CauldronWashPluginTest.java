package com.leontab.cauldronwash;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CauldronWashPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(CauldronWashPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void waterChangesTheRightThings() {
        assertEquals(Material.LIGHT_BLUE_CONCRETE, CauldronWashPlugin.wash(Material.LIGHT_BLUE_CONCRETE_POWDER));
        assertEquals(Material.WHITE_WOOL, CauldronWashPlugin.wash(Material.RED_WOOL));
        assertEquals(Material.GLASS, CauldronWashPlugin.wash(Material.LIME_STAINED_GLASS));
        assertNull(CauldronWashPlugin.wash(Material.WHITE_WOOL));
        assertNull(CauldronWashPlugin.wash(Material.MOSS_CARPET));
        assertNull(CauldronWashPlugin.wash(Material.DIAMOND));
    }

    @Test
    void withoutACauldronNothingHappens() {
        Item item = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.RED_WOOL, 5));
        server.getPluginManager().callEvent(new PlayerDropItemEvent(player, item));
        server.getScheduler().performTicks(20);
        assertEquals(Material.RED_WOOL, item.getItemStack().getType());
    }
}
