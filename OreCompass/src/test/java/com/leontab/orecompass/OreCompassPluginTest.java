package com.leontab.orecompass;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OreCompassPluginTest {

    private ServerMock server;
    private OreCompassPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OreCompassPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "orecompass.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theNearestIsFound() {
        Block middle = player.getLocation().getBlock();
        middle.getRelative(5, 0, 0).setType(Material.IRON_ORE);
        middle.getRelative(0, 3, 0).setType(Material.DEEPSLATE_IRON_ORE);
        assertEquals(middle.getRelative(0, 3, 0), OreCompassPlugin.find(middle, "IRON_ORE", 8));
        assertNull(OreCompassPlugin.find(middle, "GOLD_ORE", 8));
        plugin.search(player, "IRON_ORE");
        assertEquals("§aThe needle points to iron ore, 3 blocks higher.", player.nextMessage());
        plugin.search(player, "GOLD_ORE");
        assertEquals("§eThere is no gold ore within 10 blocks.", player.nextMessage());
    }

    @Test
    void sneakingChoosesTheOre() {
        player.performCommand("orecompass");
        player.nextMessage();
        player.setSneaking(true);
        for (String ore : List.of("iron ore", "gold ore")) {
            server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                    player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
            assertEquals("§bYou search " + ore + " now.", player.nextMessage());
        }
    }
}
