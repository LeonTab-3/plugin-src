package com.leontab.summonstaff;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Wolf;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SummonStaffPluginTest {

    private ServerMock server;
    private SummonStaffPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SummonStaffPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "summonstaff.give", true);
        player.performCommand("summonstaff");
        player.nextMessage();
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thePackDisappears() {
        assertEquals(3, plugin.ghosts.size());
        Wolf wolf = plugin.ghosts.iterator().next();
        assertEquals(player, wolf.getOwner());
        server.getScheduler().performTicks(30 * 20);
        assertTrue(plugin.ghosts.isEmpty());
        assertTrue(wolf.isDead());
    }

    @Test
    void theStaffNeedsARest() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertTrue(player.nextMessage().startsWith("§cWait "));
        assertEquals(3, plugin.ghosts.size());
    }
}
