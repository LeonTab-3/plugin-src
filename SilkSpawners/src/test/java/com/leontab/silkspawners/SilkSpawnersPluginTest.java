package com.leontab.silkspawners;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SilkSpawnersPluginTest {

    private ServerMock server;
    private SilkSpawnersPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SilkSpawnersPlugin.class);
        player = server.addPlayer("Player");
        // MockBukkit does not read the default from the plugin.yml
        player.addAttachment(plugin, "silkspawners.mine", true);
        block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.SPAWNER);
        CreatureSpawner spawner = (CreatureSpawner) block.getState();
        spawner.setSpawnedType(EntityType.BLAZE);
        spawner.update();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private List<ItemStack> mine(Material tool, boolean silkTouch) {
        ItemStack item = new ItemStack(tool);
        if (silkTouch) {
            item.addUnsafeEnchantment(Enchantment.SILK_TOUCH, 1);
        }
        player.getInventory().setItemInMainHand(item);
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        event.setExpToDrop(20);
        server.getPluginManager().callEvent(event);
        assertEquals(silkTouch && tool != Material.IRON_SHOVEL ? 0 : 20, event.getExpToDrop());
        return player.getWorld().getEntitiesByClass(Item.class).stream().map(Item::getItemStack).toList();
    }

    @Test
    void spawnerKeepsItsMob() {
        List<ItemStack> drops = mine(Material.IRON_PICKAXE, true);
        assertEquals(1, drops.size());

        Block other = player.getWorld().getBlockAt(5, 50, 0);
        other.setType(Material.SPAWNER);
        server.getPluginManager().callEvent(new BlockPlaceEvent(other, other.getState(),
                other.getRelative(BlockFace.DOWN), drops.get(0), player, true, EquipmentSlot.HAND));
        assertEquals(EntityType.BLAZE, ((CreatureSpawner) other.getState()).getSpawnedType());
    }

    @Test
    void otherToolsGiveNothing() {
        assertTrue(mine(Material.IRON_PICKAXE, false).isEmpty());
        assertTrue(mine(Material.IRON_SHOVEL, true).isEmpty());
    }

    @Test
    void emptySpawnerIsPossible() {
        assertEquals(new ItemStack(Material.SPAWNER), plugin.createItem(null));
    }
}
