package com.leontab.throwingknife;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThrowingKnifePluginTest {

    private ServerMock server;
    private ThrowingKnifePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ThrowingKnifePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "throwingknife.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void hit(boolean isKnife, PlayerMock victim) {
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        if (isKnife) {
            ball.getPersistentDataContainer().set(new NamespacedKey(plugin, "flying"), PersistentDataType.BYTE,
                    (byte) 1);
        }
        server.getPluginManager().callEvent(new ProjectileHitEvent(ball, victim));
    }

    @Test
    void knivesHurtAndFallDown() {
        PlayerMock victim = server.addPlayer();
        hit(false, victim);
        assertEquals(20, victim.getHealth());
        hit(true, victim);
        assertEquals(15, victim.getHealth());
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
