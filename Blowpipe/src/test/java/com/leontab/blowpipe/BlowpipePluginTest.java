package com.leontab.blowpipe;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Zombie;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlowpipePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Zombie zombie;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        BlowpipePlugin plugin = MockBukkit.load(BlowpipePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "blowpipe.give", true);
        player.performCommand("blowpipe");
        player.nextMessage();
        player.setLocation(new Location(player.getWorld(), 0.5, 5, 0.5, 0, 0));
        zombie = player.getWorld().spawn(new Location(player.getWorld(), 0.5, 6, 8), Zombie.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        return player.nextMessage();
    }

    @Test
    void aDartMakesSleepy() {
        player.getInventory().addItem(new ItemStack(Material.CACTUS));
        assertEquals("§aHit!", click());
        assertTrue(zombie.hasPotionEffect(PotionEffectType.SLOW));
        assertFalse(player.getInventory().contains(Material.CACTUS));
    }

    @Test
    void wallsStopIt() {
        assertEquals(zombie, BlowpipePlugin.aim(player, 20));
        assertNull(BlowpipePlugin.aim(player, 3));
        player.getWorld().getBlockAt(0, 6, 4).setType(Material.GLASS);
        assertNull(BlowpipePlugin.aim(player, 20));
        assertEquals("§cYou need a cactus as a dart.", click());
    }
}
