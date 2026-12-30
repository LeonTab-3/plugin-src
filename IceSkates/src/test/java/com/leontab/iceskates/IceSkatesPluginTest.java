package com.leontab.iceskates;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IceSkatesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        IceSkatesPlugin plugin = MockBukkit.load(IceSkatesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "iceskates.give", true);
        player.performCommand("iceskates");
        player.getInventory().setBoots(player.getInventory().getItemInMainHand());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void iceMakesFast() {
        player.getLocation().getBlock().getRelative(BlockFace.DOWN).setType(Material.PACKED_ICE);
        server.getScheduler().performTicks(5);
        assertTrue(player.hasPotionEffect(PotionEffectType.SPEED));
        player.getLocation().getBlock().getRelative(BlockFace.DOWN).setType(Material.STONE);
        server.getScheduler().performTicks(5);
        assertFalse(player.hasPotionEffect(PotionEffectType.SPEED));
        assertTrue(player.hasPotionEffect(PotionEffectType.SLOW));
    }

    @Test
    void otherBootsDoNothing() {
        player.getInventory().setBoots(new ItemStack(Material.LEATHER_BOOTS));
        server.getScheduler().performTicks(10);
        assertFalse(player.hasPotionEffect(PotionEffectType.SLOW));
    }
}
