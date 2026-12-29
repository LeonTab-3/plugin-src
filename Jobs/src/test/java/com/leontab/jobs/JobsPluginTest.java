package com.leontab.jobs;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.LivingEntityMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JobsPluginTest {

    private ServerMock server;
    private JobsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(JobsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block mine(Material type, Material drop) {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(type);
        Item item = player.getWorld().dropItem(block.getLocation(), new ItemStack(drop));
        server.getPluginManager().callEvent(
                new BlockDropItemEvent(block, block.getState(), player, new ArrayList<>(List.of(item))));
        return block;
    }

    private void mine(int times, Material type, Material drop) {
        for (int i = 0; i < times; i++) {
            mine(type, drop);
        }
    }

    private boolean isPaid() {
        return player.getInventory().contains(Material.EMERALD);
    }

    @Test
    void minersGetPaid() {
        player.performCommand("job miner");
        mine(14, Material.IRON_ORE, Material.RAW_IRON);
        assertFalse(isPaid());
        mine(1, Material.IRON_ORE, Material.RAW_IRON);
        assertTrue(isPaid());
    }

    @Test
    void silkTouchIsNotPaid() {
        player.performCommand("job miner");
        mine(20, Material.IRON_ORE, Material.IRON_ORE);
        assertFalse(isPaid());
    }

    @Test
    void onlyTheOwnJobIsPaid() {
        mine(20, Material.IRON_ORE, Material.RAW_IRON);
        player.performCommand("job lumberjack");
        mine(20, Material.IRON_ORE, Material.RAW_IRON);
        assertFalse(isPaid());
        mine(40, Material.OAK_LOG, Material.OAK_LOG);
        assertTrue(isPaid());
    }

    @Test
    void placedLogsAreNotPaid() {
        player.performCommand("job lumberjack");
        ItemStack log = new ItemStack(Material.OAK_LOG);
        for (int i = 0; i < 50; i++) {
            Block block = player.getWorld().getBlockAt(0, 50, 0);
            block.setType(Material.OAK_LOG);
            server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(),
                    block.getRelative(BlockFace.DOWN), log, player, true, EquipmentSlot.HAND));
            mine(Material.OAK_LOG, Material.OAK_LOG);
        }
        assertFalse(isPaid());
    }

    @Test
    void huntersGetPaid() {
        player.performCommand("job hunter");
        for (int i = 0; i < 10; i++) {
            LivingEntityMock zombie = (LivingEntityMock) player.getWorld()
                    .spawnEntity(player.getLocation(), EntityType.ZOMBIE);
            zombie.setKiller(player);
            server.getPluginManager().callEvent(new EntityDeathEvent(zombie, new ArrayList<>(), 0));
        }
        assertTrue(isPaid());
    }

    @Test
    void changingTheJobStartsFromZero() {
        player.performCommand("job miner");
        mine(14, Material.IRON_ORE, Material.RAW_IRON);
        player.performCommand("job farmer");
        player.performCommand("job miner");
        mine(1, Material.IRON_ORE, Material.RAW_IRON);
        assertFalse(isPaid());
        assertEquals(Job.MINER, plugin.jobOf(player));
    }

    @Test
    void deadHuntersFindTheirPayOnTheGround() {
        player.performCommand("job hunter");
        player.setHealth(0);
        for (int i = 0; i < 10; i++) {
            LivingEntityMock zombie = (LivingEntityMock) player.getWorld()
                    .spawnEntity(player.getLocation(), EntityType.ZOMBIE);
            zombie.setKiller(player);
            server.getPluginManager().callEvent(new EntityDeathEvent(zombie, new ArrayList<>(), 0));
        }
        assertFalse(isPaid());
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
