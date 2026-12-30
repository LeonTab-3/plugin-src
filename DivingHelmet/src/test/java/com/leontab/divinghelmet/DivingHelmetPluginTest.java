package com.leontab.divinghelmet;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DivingHelmetPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        DivingHelmetPlugin plugin = MockBukkit.load(DivingHelmetPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "divinghelmet.give", true);
        player.performCommand("divinghelmet");
        player.getInventory().setHeldItemSlot(0);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aClickPutsItOn() {
        assertEquals(Material.GLASS, player.getInventory().getHelmet().getType());
        assertTrue(player.getInventory().getItemInMainHand().getType().isAir());
    }

    @Test
    void divingIsEasy() {
        player.setLocation(new Location(player.getWorld(), 0.5, 10, 0.5));
        player.setRemainingAir(5);
        server.getScheduler().performTicks(20);
        assertEquals(5, player.getRemainingAir());
        player.getEyeLocation().getBlock().setType(Material.WATER);
        server.getScheduler().performTicks(20);
        assertEquals(player.getMaximumAir(), player.getRemainingAir());
        assertTrue(player.hasPotionEffect(PotionEffectType.CONDUIT_POWER));
    }
}
