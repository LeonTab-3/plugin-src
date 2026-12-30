package com.leontab.sonarpulse;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Zombie;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SonarPulsePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SonarPulsePlugin plugin = MockBukkit.load(SonarPulsePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "sonarpulse.give", true);
        player.performCommand("sonar");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String pulse() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        return player.nextMessage();
    }

    @Test
    void mobsGlow() {
        PlayerMock other = server.addPlayer();
        Zombie zombie = player.getWorld().spawn(player.getLocation().add(20, 0, 0), Zombie.class);
        player.getWorld().spawn(player.getLocation().add(10, 0, 0), Cow.class);
        player.getWorld().spawn(player.getLocation().add(12, 0, 0), Cow.class);
        assertEquals("§3Around you: 2x cow, 1x zombie", pulse());
        assertTrue(zombie.hasPotionEffect(PotionEffectType.GLOWING));
        assertFalse(other.hasPotionEffect(PotionEffectType.GLOWING));
    }

    @Test
    void itAlsoFindsNothing() {
        assertEquals("§3Nothing moves around you.", pulse());
    }
}
