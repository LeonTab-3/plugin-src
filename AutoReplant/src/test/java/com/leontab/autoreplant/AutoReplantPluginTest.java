package com.leontab.autoreplant;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class AutoReplantPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block crop;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AutoReplantPlugin.class);
        player = server.addPlayer("Player");
        crop = player.getWorld().getBlockAt(0, 50, 0);
        crop.getRelative(0, -1, 0).setType(Material.FARMLAND);
        player.getInventory().addItem(new ItemStack(Material.WHEAT_SEEDS, 2));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    // MockBukkit has no crops that can grow
    private static Ageable wheat(int startAge) {
        int[] age = {startAge};
        return (Ageable) Proxy.newProxyInstance(Ageable.class.getClassLoader(), new Class<?>[]{Ageable.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getMaterial" -> Material.WHEAT;
                    case "getAge" -> age[0];
                    case "getMaximumAge" -> 7;
                    case "setAge" -> {
                        age[0] = (int) args[0];
                        yield null;
                    }
                    case "clone" -> wheat(age[0]);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private void harvest(int age) {
        crop.setBlockData(wheat(age));
        server.getPluginManager().callEvent(new BlockBreakEvent(crop, player));
        crop.setType(Material.AIR);
        server.getScheduler().performOneTick();
    }

    private boolean hasSeeds(int amount) {
        return player.getInventory().contains(Material.WHEAT_SEEDS, amount);
    }

    @Test
    void ripeCropsAreReplanted() {
        harvest(7);
        assertEquals(Material.WHEAT, crop.getType());
        BlockData data = crop.getBlockData();
        assertEquals(0, ((Ageable) data).getAge());
        assertTrue(hasSeeds(1));
    }

    @Test
    void youngCropsAreNotReplanted() {
        harvest(6);
        assertEquals(Material.AIR, crop.getType());
        assertTrue(hasSeeds(2));
    }

    @Test
    void sneakingRemovesTheCrop() {
        player.setSneaking(true);
        harvest(7);
        assertEquals(Material.AIR, crop.getType());
    }

    @Test
    void nothingGrowsWithoutSeeds() {
        player.getInventory().clear();
        harvest(7);
        assertEquals(Material.AIR, crop.getType());
    }
}
