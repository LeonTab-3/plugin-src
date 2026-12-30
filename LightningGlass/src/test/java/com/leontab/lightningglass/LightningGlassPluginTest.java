package com.leontab.lightningglass;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LightningGlassPluginTest {

    private ServerMock server;
    private LightningGlassPlugin plugin;
    private PlayerMock player;
    private Block place;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LightningGlassPlugin.class);
        player = server.addPlayer("Player");
        place = player.getWorld().getBlockAt(5, 5, 5);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void sandBecomesGlass() {
        Block sand = place.getRelative(1, -1, 0);
        Block corner = place.getRelative(2, -1, 2);
        Block copper = place.getRelative(BlockFace.DOWN);
        sand.setType(Material.SAND);
        corner.setType(Material.SAND);
        copper.setType(Material.OXIDIZED_COPPER);
        plugin.strike(place);
        assertEquals(Material.GLASS, sand.getType());
        assertEquals(Material.SAND, corner.getType());
        assertEquals(Material.COPPER_BLOCK, copper.getType());
    }

    @Test
    void goldChargesTheTool() {
        ItemStack sword = new ItemStack(Material.IRON_SWORD);
        Damageable meta = (Damageable) sword.getItemMeta();
        meta.setDamage(100);
        sword.setItemMeta(meta);
        player.getInventory().setItemInMainHand(sword);
        player.setLocation(new Location(player.getWorld(), 6, 5, 5));
        plugin.strike(place);
        assertNull(player.nextMessage());
        place.getRelative(BlockFace.DOWN).setType(Material.GOLD_BLOCK);
        player.setSneaking(true);
        plugin.strike(place);
        assertEquals("§bThe lightning has repaired your item.", player.nextMessage());
        assertEquals(0, ((Damageable) player.getInventory().getItemInMainHand().getItemMeta()).getDamage());
    }
}
