package com.leontab.flamethrower;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlamethrowerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Zombie front;
    private Zombie back;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        FlamethrowerPlugin plugin = MockBukkit.load(FlamethrowerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "flamethrower.give", true);
        player.performCommand("flamethrower");
        player.nextMessage();
        player.setLocation(new Location(player.getWorld(), 0.5, 5, 0.5, 0, 0));
        front = player.getWorld().spawn(new Location(player.getWorld(), 0.5, 5, 4), Zombie.class);
        back = player.getWorld().spawn(new Location(player.getWorld(), 0.5, 5, -4), Zombie.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void onlyWhatIsInFrontBurns() {
        player.getInventory().addItem(new ItemStack(Material.CHARCOAL));
        click();
        assertEquals(80, front.getFireTicks());
        assertEquals(18, front.getHealth());
        assertEquals(20, back.getHealth());
        assertFalse(player.getInventory().contains(Material.CHARCOAL));
    }

    @Test
    void withoutCoalItIsEmpty() {
        click();
        assertEquals("§cYou need coal.", player.nextMessage());
        assertEquals(20, front.getHealth());
    }
}
