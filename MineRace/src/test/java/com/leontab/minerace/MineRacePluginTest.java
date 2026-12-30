package com.leontab.minerace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MineRacePluginTest {

    private ServerMock server;
    private MineRacePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MineRacePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "minerace.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("minerace");
        friend.performCommand("minerace");
        player.performCommand("minerace start");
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

    private void dig(PlayerMock who, Material type) {
        Block block = who.getLocation().getBlock().getRelative(BlockFace.DOWN);
        block.setType(type);
        server.getPluginManager().callEvent(new BlockBreakEvent(block, who));
    }

    @Test
    void oresHaveAValue() {
        dig(player, Material.STONE);
        assertEquals(List.of(), heard(player));
        dig(player, Material.DIAMOND_ORE);
        dig(player, Material.COAL_ORE);
        assertEquals(List.of("§a+8, you have 8 points.", "§a+1, you have 9 points."), heard(player));
        dig(friend, Material.EMERALD_ORE);
        game.timeUp();
        assertTrue(heard(friend).contains("§6Player won Mine Race!"));
    }

    @Test
    void everybodyHasTheSameCube() {
        Block one = game.sky().getBlock();
        for (int i = 0; i < 9; i++) {
            assertEquals(one.getRelative(i, i, i).getType(), one.getRelative(14 + i, i, i).getType());
        }
        game.end();
        assertEquals(Material.AIR, one.getType());
    }
}
