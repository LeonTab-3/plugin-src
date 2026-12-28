package com.leontab.healthbar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HealthBarPluginTest {

    private ServerMock server;
    private HealthBarPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HealthBarPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "healthbar.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBarShowsTheHealth() {
        assertEquals("§c❤❤❤❤❤§8❤❤❤❤❤§f 10/20", HealthBarPlugin.bar(10, 20, 10));
        assertEquals("§c❤§8❤❤❤❤❤❤❤❤❤§f 1/20", HealthBarPlugin.bar(0.2, 20, 10));
        assertEquals("§c§8❤❤❤❤❤❤❤❤❤❤§f 0/20", HealthBarPlugin.bar(0, 20, 10));
        assertEquals("§c❤❤❤❤❤❤❤❤❤❤§8§f 24/20", HealthBarPlugin.bar(24, 20, 10));
    }

    @Test
    void hittingShowsTheBar() {
        LivingEntity zombie = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        zombie.setHealth(10);
        assertTrue(plugin.describe(zombie).endsWith("10/20"));
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, zombie,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5));
        server.getScheduler().performOneTick();
        assertNotNull(player.nextMessage());
    }
}
