package com.leontab.zipline;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Item;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ZiplinePluginTest {

    private ServerMock server;
    private ZiplinePlugin plugin;
    private PlayerMock player;
    private Block high;
    private Block low;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ZiplinePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "zipline.use", true);
        high = player.getWorld().getBlockAt(0, 30, 0);
        low = player.getWorld().getBlockAt(20, 20, 0);
        high.setType(Material.OAK_FENCE);
        low.setType(Material.OAK_FENCE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(Block block) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                hand.getType().isAir() ? null : hand, block, BlockFace.UP, EquipmentSlot.HAND));
    }

    private void build() {
        player.getInventory().setItemInMainHand(plugin.createItem());
        click(low);
        click(high);
    }

    private void buildAndEmptyHand() {
        build();
        assertEquals(0, player.getInventory().getItemInMainHand().getAmount());
        player.getInventory().setItemInMainHand(null);
    }

    @Test
    void itStartsAtTheHigherFence() {
        buildAndEmptyHand();
        click(low);
        assertFalse(plugin.isRiding(player));
        click(high);
        assertTrue(plugin.isRiding(player));
        assertTrue(player.isInsideVehicle());
    }

    @Test
    void leavingEndsTheRide() {
        buildAndEmptyHand();
        click(high);
        assertTrue(plugin.isRiding(player));
        player.leaveVehicle();
        server.getScheduler().performOneTick();
        assertFalse(plugin.isRiding(player));
        assertTrue(player.getWorld().getEntitiesByClass(ArmorStand.class).isEmpty());
    }

    @Test
    void aWallIsInTheWay() {
        player.getWorld().getBlockAt(10, 26, 0).setType(Material.STONE);
        build();
        assertTrue(plugin.getLines().isEmpty());
        assertEquals(plugin.createItem(), player.getInventory().getItemInMainHand());
    }

    @Test
    void steepAndLongRopesAreNotAllowed() {
        low = player.getWorld().getBlockAt(6, 20, 0);
        low.setType(Material.OAK_FENCE);
        build();
        low = player.getWorld().getBlockAt(100, 20, 0);
        low.setType(Material.OAK_FENCE);
        build();
        assertTrue(plugin.getLines().isEmpty());
    }

    @Test
    void withoutAFenceTheRopeFallsDown() {
        build();
        low.setType(Material.AIR);
        low.getChunk().load(); // MockBukkit does not do this on its own
        plugin.checkLines();
        assertTrue(plugin.getLines().isEmpty());
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
    }

    @Test
    void linesSurviveARestart() {
        build();
        List<Line> before = List.copyOf(plugin.getLines());
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals(1, before.size());
        assertEquals(before, plugin.getLines());
    }

    @Test
    void theRopeGoesFromTopToTop() {
        Line line = Line.between("world", new Vector(0, 20, 0), new Vector(30, 60, 0));
        assertEquals(50, line.length());
        assertEquals(new Vector(30.5, 61.5, 0.5), line.at(0));
        assertEquals(new Vector(15.5, 41.5, 0.5), line.at(25));
        assertEquals(new Vector(0.5, 21.5, 0.5), line.at(99));
    }

    @Test
    void aDamagedFileIsKept() throws IOException {
        plugin.getDataFolder().mkdirs();
        Files.writeString(new File(plugin.getDataFolder(), "ziplines.yml").toPath(), "a: [broken");
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        String[] kept = plugin.getDataFolder().list((folder, name) -> name.startsWith("ziplines.yml.broken-"));
        assertEquals(1, kept.length);
    }
}
