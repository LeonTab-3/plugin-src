package com.leontab.jetpack;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JetpackPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock pilot;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        JetpackPlugin plugin = MockBukkit.load(JetpackPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "jetpack.give", true);
        pilot = new PlayerMock(server, "Pilot") {
            @Override
            public boolean isOnGround() {
                return false;
            }
        };
        server.addPlayer(pilot);
        player.performCommand("jetpack Pilot");
        pilot.getInventory().setChestplate(pilot.getInventory().getItem(0));
        pilot.getInventory().setItem(0, null);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void coalLiftsThePlayer() {
        pilot.getInventory().setItem(1, new ItemStack(Material.COAL, 2));
        pilot.setSneaking(true);
        server.getScheduler().performTicks(100);
        assertTrue(pilot.getVelocity().getY() > 0);
        assertEquals(1, pilot.getInventory().getItem(1).getAmount());
        server.getScheduler().performTicks(100);
        assertNull(pilot.getInventory().getItem(1));
    }

    @Test
    void nothingHappensWithoutCoal() {
        pilot.setSneaking(true);
        server.getScheduler().performTicks(20);
        assertEquals(0, pilot.getVelocity().getY());
    }

    @Test
    void coalWithANameIsNoFuel() {
        ItemStack coal = new ItemStack(Material.COAL);
        ItemMeta meta = coal.getItemMeta();
        meta.setDisplayName("Diamond of the poor");
        coal.setItemMeta(meta);
        pilot.getInventory().setItem(1, coal);
        pilot.setSneaking(true);
        server.getScheduler().performTicks(20);
        assertEquals(0, pilot.getVelocity().getY());
    }
}
