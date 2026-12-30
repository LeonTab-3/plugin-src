package com.leontab.fireworkwand;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Firework;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FireworkWandPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        FireworkWandPlugin plugin = MockBukkit.load(FireworkWandPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "fireworkwand.give", true);
        player.performCommand("fireworkwand");
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void fireworksAreHarmless() {
        Firework firework = player.getWorld().getEntitiesByClass(Firework.class).iterator().next();
        assertEquals(1, firework.getFireworkMeta().getEffectsSize());
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(firework, player,
                EntityDamageEvent.DamageCause.ENTITY_EXPLOSION, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void everyEffectHasColors() {
        for (int i = 0; i < 50; i++) {
            int colors = FireworkWandPlugin.effect().getColors().size();
            assertTrue(colors >= 1 && colors <= 3);
        }
    }
}
