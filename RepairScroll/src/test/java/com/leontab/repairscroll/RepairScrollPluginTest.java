package com.leontab.repairscroll;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepairScrollPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        RepairScrollPlugin plugin = MockBukkit.load(RepairScrollPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "repairscroll.give", true);
        player.performCommand("repairscroll");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String use() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        return player.nextMessage();
    }

    @Test
    void brokenItemsAreRepaired() {
        assertEquals("§cHold a broken item in your other hand.", use());
        ItemStack pickaxe = new ItemStack(Material.IRON_PICKAXE);
        Damageable meta = (Damageable) pickaxe.getItemMeta();
        meta.setDamage(100);
        pickaxe.setItemMeta(meta);
        player.getInventory().setItemInOffHand(pickaxe);
        assertEquals("§aIt is as good as new.", use());
        assertEquals(0, ((Damageable) player.getInventory().getItemInOffHand().getItemMeta()).getDamage());
    }

    @Test
    void theScrollIsUsedUp() {
        ItemStack pickaxe = new ItemStack(Material.IRON_PICKAXE);
        Damageable meta = (Damageable) pickaxe.getItemMeta();
        meta.setDamage(1);
        pickaxe.setItemMeta(meta);
        player.performCommand("repairscroll");
        player.nextMessage();
        player.getInventory().setItemInOffHand(pickaxe);
        use();
        assertEquals(1, player.getInventory().getItem(0).getAmount());
        assertEquals("§cHold a broken item in your other hand.", use());
        assertEquals(1, player.getInventory().getItem(0).getAmount());
    }
}
