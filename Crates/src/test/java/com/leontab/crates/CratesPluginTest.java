package com.leontab.crates;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CratesPluginTest {

    private ServerMock server;
    private CratesPlugin plugin;
    private PlayerMock admin;
    private PlayerMock player;
    private Block chest;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CratesPlugin.class);
        admin = server.addPlayer("Admin");
        player = server.addPlayer("Player");
        admin.addAttachment(plugin, "crates.manage", true);
        chest = player.getWorld().getBlockAt(0, 50, 0);
        chest.setType(Material.CHEST);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(PlayerMock who) {
        PlayerInteractEvent event = new PlayerInteractEvent(who, Action.RIGHT_CLICK_BLOCK,
                who.getInventory().getItemInMainHand(), chest, BlockFace.UP, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertEquals(Event.Result.DENY, event.useInteractedBlock());
    }

    private void placeCrate() {
        admin.performCommand("crate set common");
        click(admin);
        assertEquals("common", plugin.crateOf(chest));
    }

    @Test
    void aKeyOpensTheCrateOnce() {
        placeCrate();
        player.getInventory().setItemInMainHand(plugin.createKey("common", 1));
        click(player);
        assertFalse(player.getInventory().contains(Material.TRIPWIRE_HOOK));
        assertFalse(player.getInventory().isEmpty());
        player.getInventory().clear();
        click(player);
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void otherKeysDoNotFit() {
        placeCrate();
        player.getInventory().setItemInMainHand(plugin.createKey("rare", 1));
        click(player);
        assertTrue(player.getInventory().contains(Material.TRIPWIRE_HOOK));
        player.getInventory().setItemInMainHand(new ItemStack(Material.TRIPWIRE_HOOK));
        click(player);
        assertTrue(player.getInventory().contains(Material.TRIPWIRE_HOOK));
    }

    @Test
    void cratesCannotBeBroken() {
        placeCrate();
        BlockBreakEvent event = new BlockBreakEvent(chest, player);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        admin.performCommand("crate remove");
        click(admin);
        assertNull(plugin.crateOf(chest));
    }

    @Test
    void theAdminGivesKeys() {
        admin.performCommand("crate key Player rare 3");
        assertTrue(player.getInventory().containsAtLeast(plugin.createKey("rare", 1), 3));
    }

    @Test
    void theWeightsDecide() {
        List<Prize> prizes = List.of(Prize.parse("DIRT 1 3"), Prize.parse("DIAMOND 2 1"));
        assertEquals(4, Prize.sumOf(prizes));
        assertEquals("1x dirt", Prize.pick(prizes, 2).toString());
        assertEquals("2x diamond", Prize.pick(prizes, 3).toString());
        assertNull(Prize.parse("DIRT 1"));
        assertNull(Prize.parse("DIRT 65 1"));
        assertNull(Prize.parse("NOTHING 1 1"));
    }
}
