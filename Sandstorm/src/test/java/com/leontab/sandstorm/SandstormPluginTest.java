package com.leontab.sandstorm;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SandstormPluginTest {

    private ServerMock server;
    private SandstormPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SandstormPlugin.class);
        player = server.addPlayer("Player");
        player.getWorld().setStorm(true);
        player.setLocation(new Location(player.getWorld(), 3.5, 5, 3.5));
        player.getEyeLocation().getBlock().setBiome(Biome.DESERT);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aHelmetProtects() {
        player.getInventory().setHelmet(new ItemStack(Material.LEATHER_HELMET));
        plugin.check(player);
        assertFalse(player.hasPotionEffect(PotionEffectType.BLINDNESS));
        player.getInventory().setHelmet(null);
        plugin.check(player);
        assertTrue(player.hasPotionEffect(PotionEffectType.BLINDNESS));
    }

    @Test
    void onlyInTheDesertDuringRain() {
        player.getWorld().setStorm(false);
        plugin.check(player);
        player.getWorld().setStorm(true);
        player.getEyeLocation().getBlock().setBiome(Biome.PLAINS);
        plugin.check(player);
        assertFalse(player.hasPotionEffect(PotionEffectType.BLINDNESS));
    }

    @Test
    void aRoofProtects() {
        player.getWorld().getBlockAt(3, 9, 3).setType(Material.OAK_PLANKS);
        plugin.check(player);
        assertFalse(player.hasPotionEffect(PotionEffectType.BLINDNESS));
    }
}
