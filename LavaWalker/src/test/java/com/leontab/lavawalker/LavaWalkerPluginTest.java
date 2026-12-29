package com.leontab.lavawalker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LavaWalkerPluginTest {

    private ServerMock server;
    private LavaWalkerPlugin plugin;
    private PlayerMock player;
    private boolean onGround = true;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LavaWalkerPlugin.class);
        player = new PlayerMock(server, "Player") {
            @Override
            public boolean isOnGround() {
                return onGround;
            }
        };
        server.addPlayer(player);
        player.addAttachment(plugin, "lavawalker.use", true);
        player.setLocation(new Location(player.getWorld(), 0.5, 60, 0.5));
        for (int x = 1; x <= 5; x++) {
            at(x).setType(Material.LAVA);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block at(int x) {
        return player.getWorld().getBlockAt(x, 59, 0);
    }

    private void wearBoots() {
        player.getInventory().setBoots(plugin.mark(new ItemStack(Material.DIAMOND_BOOTS)));
    }

    @Test
    void lavaGetsSolidForSomeSeconds() {
        wearBoots();
        server.getScheduler().performTicks(2);
        assertEquals(Material.BASALT, at(1).getType());
        assertEquals(Material.BASALT, at(2).getType());
        assertEquals(Material.LAVA, at(3).getType());
        server.getScheduler().performTicks(200);
        assertEquals(Material.BASALT, at(1).getType()); // The player still stands there
        player.setLocation(new Location(player.getWorld(), 50, 60, 0));
        server.getScheduler().performTicks(62);
        assertEquals(Material.LAVA, at(1).getType());
        assertEquals(Material.LAVA, at(2).getType());
    }

    @Test
    void onlyTheBootsOnTheGroundWork() {
        player.getInventory().setBoots(new ItemStack(Material.DIAMOND_BOOTS));
        server.getScheduler().performTicks(4);
        assertEquals(Material.LAVA, at(1).getType());
        wearBoots();
        onGround = false;
        server.getScheduler().performTicks(4);
        assertEquals(Material.LAVA, at(1).getType());
    }

    @Test
    void nobodyCanTakeTheBlocks() {
        wearBoots();
        server.getScheduler().performTicks(2);
        player.simulateBlockBreak(at(1));
        assertEquals(Material.BASALT, at(1).getType());
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(Material.LAVA, at(1).getType());
    }

    @Test
    void otherPluginsCanForbidIt() {
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onForm(EntityBlockFormEvent event) {
                event.setCancelled(true);
            }
        }, plugin);
        wearBoots();
        server.getScheduler().performTicks(2);
        assertEquals(Material.LAVA, at(1).getType());
    }

    @Test
    void theBootsKeepTheirEnchantments() {
        ItemStack boots = new ItemStack(Material.DIAMOND_BOOTS);
        boots.addUnsafeEnchantment(Enchantment.DURABILITY, 3);
        assertEquals(3, plugin.mark(boots).getEnchantmentLevel(Enchantment.DURABILITY));
    }
}
