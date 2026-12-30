package com.leontab.skywars;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkyWarsPluginTest {

    private ServerMock server;
    private SkyWarsPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkyWarsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "skywars.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("skywars");
        friend.performCommand("skywars");
        player.performCommand("skywars start");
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
    void chestsAreFilled() {
        Inventory chest = server.createInventory(null, 27);
        Game.fill(chest, List.of(new ItemStack(Material.STONE_SWORD)));
        assertTrue(chest.contains(Material.STONE_SWORD));
    }

    @Test
    void theLastOneWins() {
        assertTrue(player.getLocation().distance(friend.getLocation()) > 20);
        Block ground = player.getLocation().subtract(0, 1, 0).getBlock();
        assertEquals(Material.GRASS_BLOCK, ground.getType());
        game.fell(friend);
        assertTrue(heard(player).contains("§6Player won SkyWars!"));
        assertEquals(Material.AIR, ground.getType());
    }
}
