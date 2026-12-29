package com.leontab.toolsaver;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ToolSaverPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ToolSaverPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canMine(int usesLeft, boolean enchanted) {
        ItemStack tool = new ItemStack(Material.IRON_PICKAXE);
        Damageable meta = (Damageable) tool.getItemMeta();
        meta.setDamage(Material.IRON_PICKAXE.getMaxDurability() - usesLeft);
        if (enchanted) {
            meta.addEnchant(Enchantment.DURABILITY, 1, true);
        }
        tool.setItemMeta(meta);
        player.getInventory().setItemInMainHand(tool);
        BlockBreakEvent event = new BlockBreakEvent(player.getWorld().getBlockAt(1, 60, 1), player);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void stopsBeforeAnEnchantedToolBreaks() {
        assertTrue(canMine(3, true));
        assertFalse(canMine(2, true));
    }

    @Test
    void normalToolsMayBreak() {
        assertTrue(canMine(1, false));
    }

    @Test
    void canBeTurnedOff() {
        assertTrue(player.performCommand("toolsaver"));
        assertTrue(canMine(1, true));
        assertTrue(player.performCommand("toolsaver"));
        assertFalse(canMine(1, true));
    }
}
