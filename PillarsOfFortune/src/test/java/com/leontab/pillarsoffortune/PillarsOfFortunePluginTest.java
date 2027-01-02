package com.leontab.pillarsoffortune;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PillarsOfFortunePluginTest {

    private ServerMock server;
    private PillarsOfFortunePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PillarsOfFortunePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pillars.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("pillars");
        friend.performCommand("pillars");
        player.performCommand("pillars start");
        game = plugin.game;
        heard(player);
        heard(friend);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static List<String> heard(PlayerMock who) {
        List<String> texts = new ArrayList<>();
        for (String text = who.nextMessage(); text != null; text = who.nextMessage()) {
            texts.add(text);
        }
        return texts;
    }

    @Test
    void everybodyGetsItems() {
        assertEquals(Material.BEDROCK, player.getLocation().subtract(0, 1, 0).getBlock().getType());
        for (int i = 0; i < 2000; i++) {
            Material item = game.randomItem();
            assertFalse(item == Material.BARRIER || item == Material.COMMAND_BLOCK || item == Material.BEDROCK);
        }
        server.getScheduler().performTicks(100);
        assertFalse(player.getInventory().isEmpty());
    }

    @Test
    void theLastOneWins() {
        game.fell(friend);
        assertTrue(heard(player).contains("§6Player won Pillars of Fortune!"));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void nothingStaysInTheWorld() {
        Block water = player.getLocation().add(1, 0, 0).getBlock();
        PlayerBucketEmptyEvent bucket = new PlayerBucketEmptyEvent(player, water, water, BlockFace.UP,
                Material.WATER_BUCKET, new ItemStack(Material.BUCKET), EquipmentSlot.HAND);
        server.getPluginManager().callEvent(bucket);
        assertFalse(bucket.isCancelled());
        water.setType(Material.WATER);

        Block next = water.getRelative(BlockFace.EAST);
        BlockFromToEvent flow = new BlockFromToEvent(water, next);
        server.getPluginManager().callEvent(flow);
        assertFalse(flow.isCancelled());
        next.setType(Material.WATER);

        // It must not run down to the ground
        BlockFromToEvent down = new BlockFromToEvent(water, water.getRelative(0, -40, 0));
        server.getPluginManager().callEvent(down);
        assertTrue(down.isCancelled());

        Item drop = water.getWorld().dropItem(water.getLocation(), new ItemStack(Material.DIAMOND_BLOCK));
        game.end();
        assertTrue(water.isEmpty());
        assertTrue(next.isEmpty());
        assertTrue(drop.isDead());
    }
}
