package com.leontab.blocklog;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BlockLogPluginTest {

    private ServerMock server;
    private BlockLogPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BlockLogPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "blocklog.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void breakBlock(int x, Material type) {
        Block block = player.getWorld().getBlockAt(x, 10, 0);
        block.setType(type);
        server.getPluginManager().callEvent(new BlockBreakEvent(block, player));
    }

    @Test
    void everyBlockHasItsOwnStory() {
        breakBlock(1, Material.STONE);
        breakBlock(1, Material.DIRT);
        breakBlock(2, Material.OAK_LOG);
        List<String> story = plugin.storyOf(player.getWorld().getBlockAt(1, 10, 0));
        assertEquals(2, story.size());
        assertTrue(story.get(0).endsWith("Player broke stone"));
        assertTrue(story.get(1).endsWith("Player broke dirt"));
        assertTrue(plugin.storyOf(player.getWorld().getBlockAt(17, 10, 0)).isEmpty());
    }

    @Test
    void theOldestChangesAreForgotten() {
        breakBlock(1, Material.STONE);
        for (int i = 0; i < 400; i++) {
            breakBlock(2, Material.DIRT);
        }
        assertTrue(plugin.storyOf(player.getWorld().getBlockAt(1, 10, 0)).isEmpty());
        assertEquals(400, plugin.storyOf(player.getWorld().getBlockAt(2, 10, 0)).size());
    }
}
