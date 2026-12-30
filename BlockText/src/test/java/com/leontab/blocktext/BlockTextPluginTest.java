package com.leontab.blocktext;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BlockTextPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        BlockTextPlugin plugin = MockBukkit.load(BlockTextPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "blocktext.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void lettersAreDrawn() {
        assertEquals(List.of("#   # ", "#   # ", "##### ", "#   # ", "#   # "), BlockTextPlugin.draw("h"));
        assertNull(BlockTextPlugin.draw("ä"));
        assertEquals(18, BlockTextPlugin.draw("A B").get(0).length());
    }

    @Test
    void theTextCanBeTakenAway() {
        player.setLocation(new Location(player.getWorld(), 0.5, 5, 0.5, 0, 0));
        player.performCommand("blocktext I");
        assertEquals("§cHold a block in your hand.", player.nextMessage());
        player.getInventory().setItemInMainHand(new ItemStack(Material.STONE));
        player.performCommand("blocktext I");
        player.nextMessage();
        Block middle = player.getWorld().getBlockAt(0, 9, 2).getRelative(-2, 0, 0);
        assertEquals(Material.STONE, middle.getType());
        assertEquals(Material.STONE, middle.getRelative(0, -4, 0).getType());
        player.performCommand("blocktext undo");
        assertEquals(Material.AIR, middle.getType());
        assertEquals("§eThe text is gone.", player.nextMessage());
        player.performCommand("blocktext undo");
        assertEquals("§cThere is nothing to undo.", player.nextMessage());
    }
}
