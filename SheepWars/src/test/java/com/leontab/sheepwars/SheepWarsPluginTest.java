package com.leontab.sheepwars;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Sheep;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SheepWarsPluginTest {

    private ServerMock server;
    private SheepWarsPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SheepWarsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "sheepwars.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("sheepwars");
        friend.performCommand("sheepwars");
        player.performCommand("sheepwars start");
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
    void sheepDestroyTheGround() {
        Location place = player.getLocation();
        Block ground = place.getBlock().getRelative(BlockFace.DOWN);
        assertEquals(Material.GRASS_BLOCK, ground.getType());
        game.explode(place);
        assertEquals(Material.AIR, ground.getType());
        assertEquals(Material.GRASS_BLOCK, ground.getRelative(4, 0, 0).getType());
        game.end();
        assertEquals(Material.AIR, ground.getRelative(4, 0, 0).getType());
    }

    @Test
    void whoFallsIsOut() {
        Sheep sheep = game.shoot(player);
        game.fell(friend);
        assertTrue(heard(friend).contains("§6Player won Sheep Wars!"));
        assertTrue(sheep.isDead());
    }

    @Test
    void theIslandsStayWhereTheyAre() {
        game.end();
        PlayerMock third = server.addPlayer("Third");
        for (PlayerMock who : List.of(player, friend, third)) {
            who.performCommand("sheepwars");
        }
        player.performCommand("sheepwars start");
        Location island = game.spawnOf(third);
        game.fell(player);
        assertEquals(island, game.spawnOf(third));
    }
}
