package com.leontab.hammer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HammerPluginTest {

    private ServerMock server;
    private HammerPlugin plugin;
    private PlayerMock player;
    private Block middle;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HammerPlugin.class);
        // MockBukkit does not know which blocks need a pickaxe
        plugin.isForPickaxes = type -> type == Material.STONE || type == Material.OBSIDIAN;
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "hammer.use", true);
        player.getInventory().setItemInMainHand(plugin.createHammer(Material.IRON_PICKAXE, "Hammer"));
        middle = player.getWorld().getBlockAt(0, 50, 0);
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    middle.getRelative(x, y, z).setType(Material.STONE);
                }
            }
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void mine(BlockFace side) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.LEFT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), middle, side));
        player.breakBlock(middle);
        server.getScheduler().performOneTick();
    }

    private long countHoles() {
        long holes = 0;
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    holes += middle.getRelative(x, y, z).getType() == Material.AIR ? 1 : 0;
                }
            }
        }
        return holes;
    }

    @Test
    void theSideDecidesTheDirection() {
        mine(BlockFace.NORTH);
        assertEquals(9, countHoles());
        assertEquals(Material.AIR, middle.getRelative(1, 1, 0).getType());
        assertEquals(Material.STONE, middle.getRelative(0, 0, 1).getType());
    }

    @Test
    void theGroundIsMinedFlat() {
        mine(BlockFace.UP);
        assertEquals(9, countHoles());
        assertEquals(Material.AIR, middle.getRelative(1, 0, 1).getType());
        assertEquals(Material.STONE, middle.getRelative(0, -1, 0).getType());
    }

    @Test
    void sneakingAndNormalPickaxesMineOneBlock() {
        player.setSneaking(true);
        mine(BlockFace.UP);
        assertEquals(1, countHoles());
        player.setSneaking(false);
        middle.setType(Material.STONE);
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_PICKAXE));
        mine(BlockFace.UP);
        assertEquals(1, countHoles());
    }

    @Test
    void obsidianAndDirtStay() {
        middle.getRelative(1, 0, 0).setType(Material.OBSIDIAN);
        middle.getRelative(-1, 0, 0).setType(Material.DIRT);
        mine(BlockFace.UP);
        assertEquals(7, countHoles());
    }
}
