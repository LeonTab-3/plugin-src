package com.leontab.piggybank;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PiggyBankPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PiggyBankPlugin plugin = MockBukkit.load(PiggyBankPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "piggybank.give", true);
        player.performCommand("piggybank");
        player.nextMessage();
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 3));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertEquals(Event.Result.DENY, event.useItemInHand());
    }

    @Test
    void diamondsGoInAndOut() {
        click();
        click();
        assertEquals(1, Diamonds.count(player));
        assertEquals("§72 diamonds", player.getInventory().getItemInMainHand().getItemMeta().getLore().get(0));
        player.performCommand("piggybank smash");
        assertEquals("§aCrash! 2 diamonds fall out.", player.nextMessage());
        assertEquals(3, Diamonds.count(player));
        assertFalse(player.getInventory().contains(Material.PIG_SPAWN_EGG));
        player.performCommand("piggybank smash");
        assertEquals("§cHold a piggy bank.", player.nextMessage());
    }

    @Test
    void stacksAreNotFilled() {
        ItemStack two = player.getInventory().getItemInMainHand();
        two.setAmount(2);
        player.getInventory().setItemInMainHand(two);
        click();
        assertEquals("§cHold only one piggy bank.", player.nextMessage());
        assertEquals(3, Diamonds.count(player));
        Entity pig = player.getWorld().spawnEntity(player.getLocation(), EntityType.PIG);
        PlayerInteractEntityEvent event = new PlayerInteractEntityEvent(player, pig, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
