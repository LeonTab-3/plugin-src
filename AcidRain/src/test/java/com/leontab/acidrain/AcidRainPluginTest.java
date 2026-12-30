package com.leontab.acidrain;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AcidRainPluginTest {

    private ServerMock server;
    private AcidRainPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AcidRainPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "acidrain.immune", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void helmetsWearOut() {
        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        int uses = 0;
        while (helmet != null) {
            helmet = AcidRainPlugin.wearOut(helmet);
            uses++;
        }
        assertEquals(Material.LEATHER_HELMET.getMaxDurability(), uses);
        assertEquals(Material.PUMPKIN, AcidRainPlugin.wearOut(new ItemStack(Material.PUMPKIN)).getType());
    }

    @Test
    void sunshineIsHarmless() {
        player.getWorld().setStorm(false);
        assertFalse(plugin.isWet(player));
    }
}
