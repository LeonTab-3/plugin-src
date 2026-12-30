package com.leontab.armorsets;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArmorSetsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ArmorSetsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void wear(String kind) {
        player.getInventory().setArmorContents(new ItemStack[]{new ItemStack(Material.valueOf(kind + "_BOOTS")),
                new ItemStack(Material.valueOf(kind + "_LEGGINGS")), new ItemStack(Material.valueOf(kind
                + "_CHESTPLATE")),
                new ItemStack(Material.valueOf(kind + "_HELMET"))});
    }

    @Test
    void aFullSetHelps() {
        wear("GOLDEN");
        server.getScheduler().performTicks(20);
        assertEquals("§bFull set: Golden", player.nextMessage());
        assertTrue(player.hasPotionEffect(PotionEffectType.FAST_DIGGING));
        server.getScheduler().performTicks(40);
        assertNull(player.nextMessage());
    }

    @Test
    void mixedPartsDoNot() {
        wear("IRON");
        player.getInventory().setHelmet(new ItemStack(Material.DIAMOND_HELMET));
        assertEquals("", ArmorSetsPlugin.set(player.getInventory().getArmorContents()));
        player.getInventory().setHelmet(null);
        assertEquals("", ArmorSetsPlugin.set(player.getInventory().getArmorContents()));
    }
}
