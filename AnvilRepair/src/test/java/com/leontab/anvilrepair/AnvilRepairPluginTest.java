package com.leontab.anvilrepair;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnvilRepairPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block block;
    private ItemStack iron;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AnvilRepairPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(5, 20, 5);
        iron = new ItemStack(Material.IRON_BLOCK, 5);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, iron, block,
                BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void otherBlocksStay() {
        player.setSneaking(true);
        block.setType(Material.ANVIL);
        click();
        block.setType(Material.STONE);
        click();
        assertEquals(5, iron.getAmount());
        assertEquals(Material.STONE, block.getType());
    }

    @Test
    void withoutSneakingItOpens() {
        block.setType(Material.STONE);
        click();
        assertEquals(5, iron.getAmount());
    }
}
