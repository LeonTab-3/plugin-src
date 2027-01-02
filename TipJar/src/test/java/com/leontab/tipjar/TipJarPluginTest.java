package com.leontab.tipjar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipJarPluginTest {

    private ServerMock server;
    private TipJarPlugin plugin;
    private PlayerMock player;
    private PlayerMock guest;
    private Block pot;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TipJarPlugin.class);
        player = server.addPlayer("Player");
        guest = server.addPlayer("Guest");
        pot = player.getWorld().getBlockAt(3, 5, 3);
        pot.setType(Material.FLOWER_POT);
        plugin.place(player, pot);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(PlayerMock who) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(who, Action.RIGHT_CLICK_BLOCK,
                who.getInventory().getItemInMainHand(), pot, BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void tipsGoToTheOwner() {
        click(guest);
        assertEquals("§eThis is the tip jar of Player. Click it with a diamond.", guest.nextMessage());
        guest.getInventory().setItem(0, new ItemStack(Material.DIAMOND, 3));
        click(guest);
        click(guest);
        assertEquals(1, Diamonds.count(guest));
        player.performCommand("tipjar collect");
        assertEquals(2, Diamonds.count(player));
    }

    @Test
    void brokenJarsAreGone() {
        server.getPluginManager().callEvent(new BlockBreakEvent(pot, player));
        click(guest);
        assertNull(guest.nextMessage());
        plugin.place(guest, pot);
        assertTrue(guest.nextMessage().startsWith("§aThis is your tip jar now."));
    }

    @Test
    void explodedJarsTakeNothing() {
        pot.setType(Material.AIR);
        guest.getInventory().setItem(0, new ItemStack(Material.DIAMOND, 3));
        click(guest);
        assertEquals(3, Diamonds.count(guest));
    }
}
