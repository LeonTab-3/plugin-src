package com.leontab.luckyblock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import be.seeseemelk.mockbukkit.entity.TNTPrimedMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Zombie;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LuckyBlockPluginTest {

    private ServerMock server;
    private LuckyBlockPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LuckyBlockPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(10, 50, 10);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void place(ItemStack item) {
        block.setType(LuckyBlockPlugin.BLOCK);
        server.getPluginManager().callEvent(new BlockPlaceEvent(
                block, block.getState(), block.getRelative(0, -1, 0), item, player, true, EquipmentSlot.HAND));
    }

    // The simulated world cannot spawn TNT by itself
    private static class Tnt extends TNTPrimedMock {
        Tnt(ServerMock server) {
            super(server, UUID.randomUUID());
        }
    }

    private List<Block> explode(TNTPrimedMock tnt) {
        EntityExplodeEvent event = new EntityExplodeEvent(tnt, center(), new ArrayList<>(List.of(block)), 1);
        server.getPluginManager().callEvent(event);
        return event.blockList();
    }

    private Location center() {
        return block.getLocation().add(0.5, 0, 0.5);
    }

    @Test
    void onlyOurItemMakesALuckyBlock() {
        place(new ItemStack(LuckyBlockPlugin.BLOCK));
        assertFalse(plugin.isLuckyBlock(block));
        place(plugin.createItem(1));
        assertTrue(plugin.isLuckyBlock(block));
    }

    @Test
    void breakingItDoesNotGiveTheBlockBack() {
        place(plugin.createItem(1));
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
    }

    @Test
    void lootAndZombiesAppear() {
        plugin.run(Outcome.LOOT, player, center());
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
        plugin.run(Outcome.ZOMBIES, player, center());
        assertEquals(3, player.getWorld().getEntitiesByClass(Zombie.class).size());
    }

    @Test
    void tntDestroysNoBlocks() {
        Tnt tnt = new Tnt(server);
        assertEquals(1, explode(tnt).size()); // Normal TNT still works
        plugin.protectBlocksFrom(tnt);
        assertTrue(explode(tnt).isEmpty());
    }

    @Test
    void commandNeedsPermission() {
        player.performCommand("luckyblock Player 3");
        assertFalse(player.getInventory().contains(Material.BEEHIVE));
        player.setOp(true);
        player.performCommand("luckyblock Player 3");
        assertTrue(player.getInventory().containsAtLeast(plugin.createItem(1), 3));
    }
}
