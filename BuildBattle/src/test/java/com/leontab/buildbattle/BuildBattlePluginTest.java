package com.leontab.buildbattle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Location;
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

class BuildBattlePluginTest {

    private ServerMock server;
    private BuildBattlePlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BuildBattlePlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "buildbattle.manage", true);
        alice.setLocation(new Location(alice.getWorld(), 0, 100, 0));
        bob.setLocation(new Location(alice.getWorld(), 5, 100, 0));
        alice.performCommand("buildbattle set");
        alice.performCommand("buildbattle");
        bob.performCommand("buildbattle");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("buildbattle start");
        assertTrue(plugin.isRunning());
    }

    private Plot plotOf(int number) {
        return plugin.getBuilders().get(number).plot;
    }

    private boolean canBreak(PlayerMock player, Block block) {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private void vote(PlayerMock player, int points) {
        ItemStack item = player.getInventory().getItem(points - 1);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, item, null,
                BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void everybodyOnlyBuildsOnTheirPlot() {
        start();
        assertEquals(GameMode.CREATIVE, bob.getGameMode());
        Block own = plotOf(1).middle().getBlock();
        assertTrue(canBreak(bob, own));
        assertFalse(canBreak(alice, own));
        assertFalse(canBreak(bob, own.getRelative(0, -1, 0))); // The floor
    }

    @Test
    void theBestBuildingWins() {
        Location before = bob.getLocation();
        start();
        server.getScheduler().performTicks(5 * 60 * 20 + 1);
        assertEquals("Alice", plugin.getShown().player.getName());
        vote(bob, 2);
        server.getScheduler().performTicks(15 * 20);
        assertEquals("Bob", plugin.getShown().player.getName());
        vote(alice, 1);
        vote(alice, 5); // The last vote counts
        server.getScheduler().performTicks(15 * 20);
        assertFalse(plugin.isRunning());
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 5));
        assertTrue(alice.getInventory().isEmpty());
        assertEquals(GameMode.SURVIVAL, bob.getGameMode());
        assertEquals(before.getBlockX(), bob.getLocation().getBlockX());
    }

    @Test
    void thePlotsDisappear() {
        start();
        Block floor = plotOf(0).middle().getBlock().getRelative(0, -1, 0);
        assertEquals(Material.WHITE_CONCRETE, floor.getType());
        alice.performCommand("buildbattle stop");
        assertEquals(Material.AIR, floor.getType());
    }

    @Test
    void nothingFromTheCreativeModeStays() {
        start();
        bob.getInventory().addItem(new ItemStack(Material.DIAMOND_BLOCK, 64));
        alice.getInventory().addItem(new ItemStack(Material.DIAMOND_BLOCK, 64));
        bob.disconnect();
        assertFalse(plugin.isRunning());
        assertTrue(bob.getInventory().isEmpty());
        assertTrue(alice.getInventory().isEmpty());
        assertEquals(GameMode.SURVIVAL, alice.getGameMode());
    }

    @Test
    void nothingIsBuiltOverOtherBlocks() {
        alice.getWorld().getBlockAt(3, 105, 3).setType(Material.STONE);
        alice.performCommand("buildbattle start");
        assertFalse(plugin.isRunning());
        assertEquals(Material.STONE, alice.getWorld().getBlockAt(3, 105, 3).getType());
    }
}
