package com.leontab.remotetnt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RemoteTntPluginTest {

    private ServerMock server;
    private RemoteTntPlugin plugin;
    private PlayerMock player;
    private Block tnt;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RemoteTntPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "remotetnt.give", true);
        tnt = player.getWorld().getBlockAt(10, 5, 0);
        tnt.setType(Material.TNT);
        player.performCommand("detonator");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String click(Block block) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, block == null ? Action.RIGHT_CLICK_AIR
                : Action.RIGHT_CLICK_BLOCK, player.getInventory().getItemInMainHand(), block, BlockFace.UP,
                EquipmentSlot.HAND));
        return player.nextMessage();
    }

    @Test
    void connectedTntGoesOff() {
        assertEquals("§cThere is no connected TNT near you.", click(null));
        assertEquals("§eConnected: 1", click(tnt));
        assertNull(click(tnt));
        assertEquals("§cBoom! 1 blocks go off.", click(null));
        assertEquals(Material.AIR, tnt.getType());
        assertEquals(1, player.getWorld().getEntitiesByClass(TNTPrimed.class).size());
    }

    @Test
    void farTntWaits() {
        click(tnt);
        player.setLocation(player.getLocation().add(500, 0, 0));
        assertEquals("§cThere is no connected TNT near you.", click(null));
        assertEquals(Material.TNT, tnt.getType());
        player.setSneaking(true);
        assertEquals("§eThe detonator is empty.", click(null));
        assertTrue(plugin.marked.get(player.getUniqueId()).isEmpty());
    }
}
