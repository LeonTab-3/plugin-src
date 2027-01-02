package com.leontab.hitsounds;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HitSoundsPluginTest {

    private ServerMock server;
    private HitSoundsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HitSoundsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theSoundIsRemembered() {
        assertEquals(HitSoundsPlugin.Tone.NONE, plugin.tone(player));
        player.performCommand("hitsound");
        player.simulateInventoryClick(3);
        assertEquals("§aYour hit sound: Cow", player.nextMessage());
        assertEquals(HitSoundsPlugin.Tone.COW, plugin.tone(player));
        PlayerMock victim = server.addPlayer();
        victim.damage(1, player);
        player.assertSoundHeard(Sound.ENTITY_COW_HURT);
    }

    @Test
    void animalsMakeNoSound() {
        player.performCommand("hitsound");
        player.simulateInventoryClick(3);
        Entity cow = player.getWorld().spawnEntity(player.getLocation(), EntityType.COW);
        int before = player.getHeardSounds().size();
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, cow,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
        assertEquals(before, player.getHeardSounds().size());
        assertEquals("Bone", HitSoundsPlugin.name(HitSoundsPlugin.Tone.BONE));
    }
}
