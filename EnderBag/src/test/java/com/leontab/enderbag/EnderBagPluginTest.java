package com.leontab.enderbag;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnderBagPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        EnderBagPlugin plugin = MockBukkit.load(EnderBagPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "enderbag.give", true);
        player.performCommand("enderbag");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void use(ItemStack item) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, item, null,
                BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void theEnderChestOpens() {
        use(new ItemStack(Material.RABBIT_HIDE));
        assertNotEquals(player.getEnderChest(), player.getOpenInventory().getTopInventory());
        use(player.getInventory().getItem(0));
        assertEquals(player.getEnderChest(), player.getOpenInventory().getTopInventory());
    }

    @Test
    void blocksAreNotUsedBehindIt() {
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.LEFT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertNotEquals(player.getEnderChest(), player.getOpenInventory().getTopInventory());
    }
}
