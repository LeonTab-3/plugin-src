package com.leontab.invsee;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvSeePluginTest {

    private InvSeePlugin plugin;
    private PlayerMock admin;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(InvSeePlugin.class);
        admin = server.addPlayer("Admin");
        bob = server.addPlayer("Bob");
        admin.addAttachment(plugin, "invsee.look", true);
        bob.getInventory().setItem(3, new ItemStack(Material.DIAMOND, 9));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean seesBob() {
        return admin.getOpenInventory().getTopInventory() == bob.getInventory();
    }

    @Test
    void lookingDoesNotMeanTaking() {
        admin.performCommand("invsee Bob");
        assertTrue(seesBob());
        assertTrue(admin.simulateInventoryClick(3).isCancelled());
        admin.addAttachment(plugin, "invsee.change", true);
        assertFalse(admin.simulateInventoryClick(3).isCancelled());
    }

    @Test
    void theInventoryClosesWhenThePlayerLeaves() {
        admin.performCommand("invsee Bob");
        bob.disconnect();
        assertFalse(seesBob());
    }

    @Test
    void thePermissionIsNeeded() {
        bob.performCommand("invsee Admin");
        assertNotSame(admin.getInventory(), bob.getOpenInventory().getTopInventory());
    }
}
