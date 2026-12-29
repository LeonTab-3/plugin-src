package com.leontab.bridgeegg;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The flight is tested by the player in .github/scripts/play.js. */
class BridgeEggPluginTest {

    private ServerMock server;
    private BridgeEggPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BridgeEggPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block at(int x) {
        return player.getWorld().getBlockAt(x, 100, 50);
    }

    @Test
    void theBridgeDisappears() {
        plugin.build(at(5), player);
        assertEquals(Material.WHITE_WOOL, at(5).getType());
        assertEquals(Material.WHITE_WOOL, at(6).getType());
        server.getScheduler().performTicks(201);
        assertEquals(Material.AIR, at(5).getType());
        assertEquals(Material.AIR, at(6).getType());
    }

    @Test
    void otherBlocksStay() {
        at(5).setType(Material.STONE);
        plugin.build(at(5), player);
        server.getScheduler().performTicks(201);
        assertEquals(Material.STONE, at(5).getType());
    }

    @Test
    void nobodyGetsTheWool() {
        plugin.build(at(5), player);
        BlockBreakEvent event = new BlockBreakEvent(at(5), player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
    }

    @Test
    void otherPluginsCanProtectAPlace() {
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onPlace(BlockPlaceEvent event) {
                event.setCancelled(true);
            }
        }, plugin);
        plugin.build(at(5), player);
        assertEquals(Material.AIR, at(5).getType());
    }

    @Test
    void normalEggsAreNoBridgeEggs() {
        assertTrue(plugin.isBridgeEgg(plugin.createItem(1)));
        assertFalse(plugin.isBridgeEgg(new ItemStack(Material.EGG)));
    }
}
