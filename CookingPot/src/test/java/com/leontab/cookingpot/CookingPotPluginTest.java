package com.leontab.cookingpot;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CookingPotPluginTest {

    private ServerMock server;
    private CookingPotPlugin plugin;
    private PlayerMock player;
    private Block pot;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CookingPotPlugin.class);
        player = server.addPlayer("Player");
        pot = player.getWorld().getBlockAt(2, 6, 2);
        pot.setType(Material.WATER_CAULDRON);
        pot.getRelative(BlockFace.DOWN).setType(Material.CAMPFIRE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void add(Material food) {
        plugin.add(player.getWorld().dropItem(new Location(player.getWorld(), 2.5, 6.5, 2.5), new ItemStack(food)));
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), pot, BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void threeKindsMakeAStew() {
        add(Material.CARROT);
        add(Material.POTATO);
        click();
        assertEquals("§e2 kinds of food are cooking. Add more!", player.nextMessage());
        add(Material.BEEF);
        server.getScheduler().performTicks(220);
        click();
        assertEquals("§eThe stew is ready. Take it with a bowl.", player.nextMessage());
        for (int i = 0; i < 4; i++) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.BOWL));
            click();
            assertTrue(player.getInventory().contains(Material.RABBIT_STEW));
        }
        assertEquals(Material.CAULDRON, pot.getType());
    }

    @Test
    void aColdPotForgetsEverything() {
        add(Material.CARROT);
        pot.getRelative(BlockFace.DOWN).setType(Material.STONE);
        server.getScheduler().performTicks(20);
        assertTrue(plugin.pots.isEmpty());
    }
}
