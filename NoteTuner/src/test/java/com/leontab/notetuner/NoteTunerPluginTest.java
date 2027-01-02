package com.leontab.notetuner;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoteTunerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(NoteTunerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void notesHaveNames() {
        assertEquals("low F# (0)", NoteTunerPlugin.nameOf(0));
        assertEquals("low C (6)", NoteTunerPlugin.nameOf(6));
        assertEquals("middle F# (12)", NoteTunerPlugin.nameOf(12));
        assertEquals("high F# (24)", NoteTunerPlugin.nameOf(24));
    }

    @Test
    void theLowestComesAfterTheHighest() {
        assertEquals(3, NoteTunerPlugin.lower(4));
        assertEquals(24, NoteTunerPlugin.lower(0));
    }

    @Test
    void otherBlocksAreNotTuned() {
        Block block = player.getWorld().getBlockAt(0, 10, 0);
        block.setType(Material.STONE);
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.UP, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertNotEquals(Event.Result.DENY, event.useInteractedBlock());
    }
}
