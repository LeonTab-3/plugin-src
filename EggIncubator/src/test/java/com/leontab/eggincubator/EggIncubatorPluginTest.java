package com.leontab.eggincubator;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Chicken;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EggIncubatorPluginTest {

    private ServerMock server;
    private EggIncubatorPlugin plugin;
    private PlayerMock player;
    private Block hay;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EggIncubatorPlugin.class);
        player = server.addPlayer("Player");
        plugin.getConfig().set("chance", 100);
        hay = player.getWorld().getBlockAt(6, 6, 6);
        hay.setType(Material.HAY_BLOCK);
        player.getWorld().dropItem(new Location(player.getWorld(), 6.5, 7, 6.5), new ItemStack(Material.EGG, 3));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int chicks() {
        return player.getWorld().getEntitiesByClass(Chicken.class).size();
    }

    @Test
    void warmEggsHatch() {
        hay.getRelative(BlockFace.DOWN).setType(Material.CAMPFIRE);
        server.getScheduler().performTicks(170 * 20);
        assertEquals(0, chicks());
        server.getScheduler().performTicks(15 * 20);
        assertEquals(3, chicks());
        assertFalse(player.getWorld().getEntitiesByClass(Chicken.class).iterator().next().isAdult());
    }

    @Test
    void coldEggsStayEggs() {
        server.getScheduler().performTicks(300 * 20);
        assertEquals(0, chicks());
    }
}
