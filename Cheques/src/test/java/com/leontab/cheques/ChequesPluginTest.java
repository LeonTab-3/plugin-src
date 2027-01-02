package com.leontab.cheques;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChequesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ChequesPlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().setItem(8, new ItemStack(Material.DIAMOND, 20));
        player.performCommand("cheque 15");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void everyChequeCountsOnce() {
        assertEquals("§aHere is your cheque.", player.nextMessage());
        assertEquals(5, Diamonds.count(player));
        ItemStack copy = player.getInventory().getItemInMainHand().clone();
        assertEquals("§bCheque: 15 diamonds", copy.getItemMeta().getDisplayName());
        click();
        assertEquals("§aYou got 15 diamonds.", player.nextMessage());
        assertEquals(20, Diamonds.count(player));
        player.getInventory().setHeldItemSlot(3);
        player.getInventory().setItemInMainHand(copy);
        click();
        assertEquals("§cSomebody already cashed this cheque in.", player.nextMessage());
        assertEquals(20, Diamonds.count(player));
    }

    @Test
    void onlyRealDiamondsCount() {
        player.nextMessage();
        player.performCommand("cheque 6");
        assertEquals(5, Diamonds.count(player));
        player.getInventory().setItemInMainHand(new ItemStack(Material.PAPER));
        click();
        assertEquals(5, Diamonds.count(player));
        assertEquals(Material.PAPER, player.getInventory().getItemInMainHand().getType());
    }
}
