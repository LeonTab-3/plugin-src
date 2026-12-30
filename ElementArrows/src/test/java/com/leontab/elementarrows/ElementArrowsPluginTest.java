package com.leontab.elementarrows;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ElementArrowsPluginTest {

    private ServerMock server;
    private ElementArrowsPlugin plugin;
    private PlayerMock player;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ElementArrowsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "elementarrows.give", true);
        victim = server.addPlayer();
        victim.setLocation(player.getLocation().add(8, 0, 0));
        victim.setHealth(10);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean hit(String element) {
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        ball.setShooter(player);
        ball.getPersistentDataContainer().set(new NamespacedKey(plugin, "element"), PersistentDataType.STRING,
                element);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(ball, victim,
                EntityDamageEvent.DamageCause.PROJECTILE, 4);
        server.getPluginManager().callEvent(event);
        server.getScheduler().performOneTick();
        return event.isCancelled();
    }

    @Test
    void everyArrowIsDifferent() {
        assertFalse(hit("ice"));
        assertTrue(victim.hasPotionEffect(PotionEffectType.SLOW));
        assertTrue(hit("healing"));
        assertEquals(16, victim.getHealth());
        hit("rope");
        assertEquals(-2, victim.getVelocity().getX(), 0.01);
    }

    @Test
    void theCommandGivesThem() {
        player.performCommand("elementarrow ice");
        assertTrue(player.getInventory().contains(Material.ARROW, 16));
    }
}
