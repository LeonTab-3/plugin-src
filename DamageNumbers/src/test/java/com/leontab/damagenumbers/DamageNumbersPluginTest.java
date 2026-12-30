package com.leontab.damagenumbers;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DamageNumbersPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DamageNumbersPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void numbersDisappear() {
        PlayerMock victim = server.addPlayer();
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5));
        List<ArmorStand> stands = List.copyOf(player.getWorld().getEntitiesByClass(ArmorStand.class));
        assertEquals("§c-2.5 ❤", stands.get(0).getCustomName());
        server.getScheduler().performTicks(25);
        assertEquals(0, player.getWorld().getEntitiesByClass(ArmorStand.class).size());
    }

    @Test
    void strongHitsAreDark() {
        assertEquals("§4-5.0 ❤", DamageNumbersPlugin.format(10));
        assertEquals("§e-0.5 ❤", DamageNumbersPlugin.format(1));
    }
}
