package com.leontab.wands;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class WandsPluginTest {

    private ServerMock server;
    private WandsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WandsPlugin.class);
        player = server.addPlayer("Player");
        // Looks to the east, which is +x
        player.setLocation(new Location(player.getWorld(), 0.5, 60, 0.5, -90, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void use(ItemStack item) {
        server.getPluginManager().callEvent(
                new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, item, null, BlockFace.SELF));
    }

    private void use(Wand wand) {
        use(plugin.createItem(wand));
    }

    @Test
    void blinkGoesForwardAndHasACooldown() {
        use(Wand.BLINK);
        assertEquals(8.5, player.getLocation().getX(), 0.01);
        use(Wand.BLINK);
        assertEquals(8.5, player.getLocation().getX(), 0.01);
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(11));
        use(Wand.BLINK);
        assertEquals(16.5, player.getLocation().getX(), 0.01);
    }

    @Test
    void blinkStopsAtWalls() {
        player.getWorld().getBlockAt(4, 61, 0).setType(Material.STONE);
        use(Wand.BLINK);
        assertEquals(3.5, player.getLocation().getX(), 0.01);
    }

    @Test
    void blinkWithoutRoomCostsNothing() {
        player.getWorld().getBlockAt(1, 60, 0).setType(Material.STONE);
        use(Wand.BLINK);
        assertEquals(0.5, player.getLocation().getX(), 0.01);
        player.getWorld().getBlockAt(1, 60, 0).setType(Material.AIR);
        use(Wand.BLINK);
        assertEquals(8.5, player.getLocation().getX(), 0.01);
    }

    @Test
    void healingWandHeals() {
        use(Wand.HEALING); // Not hurt, so nothing happens
        player.setHealth(10);
        use(Wand.HEALING);
        assertEquals(16, player.getHealth());
        player.setHealth(10);
        use(Wand.HEALING);
        assertEquals(10, player.getHealth());
    }

    @Test
    void normalBlazeRodsDoNothing() {
        use(new ItemStack(Material.BLAZE_ROD));
        assertEquals(0.5, player.getLocation().getX(), 0.01);
    }
}
