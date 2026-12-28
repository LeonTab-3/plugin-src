package com.leontab.customenchants;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.LivingEntityMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomEnchantsPluginTest {

    private ServerMock server;
    private CustomEnchantsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CustomEnchantsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void hold(Material material, CustomEnchant... enchants) {
        ItemStack item = new ItemStack(material);
        for (CustomEnchant enchant : enchants) {
            plugin.add(item, enchant);
        }
        player.getInventory().setItemInMainHand(item);
    }

    private List<Item> mine(Material blockType, ItemStack drop) {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(blockType);
        List<Item> items = new ArrayList<>(List.of(player.getWorld().dropItem(block.getLocation(), drop)));
        server.getPluginManager().callEvent(new BlockDropItemEvent(block, block.getState(), player, items));
        return items;
    }

    @Test
    void enchantingCostsLevels() {
        hold(Material.IRON_PICKAXE);
        player.setLevel(19);
        player.performCommand("cenchant smelting");
        assertFalse(plugin.has(player.getInventory().getItemInMainHand(), CustomEnchant.SMELTING));
        player.setLevel(25);
        player.performCommand("cenchant smelting");
        assertTrue(plugin.has(player.getInventory().getItemInMainHand(), CustomEnchant.SMELTING));
        assertEquals(5, player.getLevel());
        assertEquals(1, player.getInventory().getItemInMainHand().getItemMeta().getLore().size());
    }

    @Test
    void enchantmentsOnlyFitOnTheirTools() {
        hold(Material.IRON_SWORD);
        player.setLevel(50);
        player.performCommand("cenchant smelting");
        assertEquals(50, player.getLevel());
        player.performCommand("cenchant vampire");
        player.performCommand("cenchant vampire"); // Only once
        assertEquals(25, player.getLevel());
    }

    @Test
    void smeltingChangesTheDrops() {
        hold(Material.IRON_PICKAXE, CustomEnchant.SMELTING);
        List<Item> drops = mine(Material.IRON_ORE, new ItemStack(Material.RAW_IRON, 3));
        assertEquals(new ItemStack(Material.IRON_INGOT, 3), drops.get(0).getItemStack());
        assertEquals(Material.DIAMOND,
                mine(Material.DIAMOND_ORE, new ItemStack(Material.DIAMOND)).get(0).getItemStack().getType());
    }

    @Test
    void itemsInsideAChestAreNotSmelted() {
        hold(Material.IRON_PICKAXE, CustomEnchant.SMELTING);
        List<Item> drops = mine(Material.CHEST, new ItemStack(Material.RAW_IRON, 3));
        assertEquals(Material.RAW_IRON, drops.get(0).getItemStack().getType());
    }

    @Test
    void telekinesisCollectsTheDrops() {
        hold(Material.IRON_PICKAXE, CustomEnchant.TELEKINESIS, CustomEnchant.SMELTING);
        assertTrue(mine(Material.IRON_ORE, new ItemStack(Material.RAW_IRON, 3)).isEmpty());
        assertTrue(player.getInventory().contains(new ItemStack(Material.IRON_INGOT, 3)));
    }

    @Test
    void normalToolsChangeNothing() {
        hold(Material.IRON_PICKAXE);
        assertEquals(1, mine(Material.IRON_ORE, new ItemStack(Material.RAW_IRON)).size());
    }

    @Test
    void vampireHeals() {
        hold(Material.IRON_SWORD, CustomEnchant.VAMPIRE);
        player.setHealth(10);
        LivingEntityMock zombie = (LivingEntityMock) player.getWorld()
                .spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        zombie.setKiller(player);
        server.getPluginManager().callEvent(new EntityDeathEvent(zombie, new ArrayList<>(), 0));
        assertEquals(12, player.getHealth());
        player.setHealth(19);
        server.getPluginManager().callEvent(new EntityDeathEvent(zombie, new ArrayList<>(), 0));
        assertEquals(20, player.getHealth());
    }
}
