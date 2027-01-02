package com.leontab.fishingnet;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FishingNetPluginTest {

    private ServerMock server;
    private FishingNetPlugin plugin;
    private PlayerMock player;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FishingNetPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "fishingnet.give", true);
        victim = server.addPlayer("Victim");
        plugin.land(victim.getLocation(), player);
        victim.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void swing(int times) {
        for (int i = 0; i < times; i++) {
            server.getPluginManager().callEvent(new PlayerAnimationEvent(victim, PlayerAnimationType.ARM_SWING));
        }
    }

    @Test
    void onlyOthersAreCaught() {
        assertTrue(victim.hasPotionEffect(PotionEffectType.SLOW));
        assertFalse(player.hasPotionEffect(PotionEffectType.SLOW));
    }

    @Test
    void aSwordCutsTheNet() {
        swing(10);
        assertNull(victim.nextMessage());
        victim.getInventory().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
        swing(4);
        assertTrue(victim.hasPotionEffect(PotionEffectType.SLOW));
        swing(1);
        assertEquals("§aYou are free.", victim.nextMessage());
        assertFalse(victim.hasPotionEffect(PotionEffectType.SLOW));
    }

    private boolean canJump(PlayerMock who) {
        PlayerJumpEvent event = new PlayerJumpEvent(who, who.getLocation(), who.getLocation());
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void nobodyJumpsInTheNet() {
        assertTrue(canJump(player));
        assertFalse(canJump(victim));
        victim.removePotionEffect(PotionEffectType.SLOW);
        assertTrue(canJump(victim));
    }
}
