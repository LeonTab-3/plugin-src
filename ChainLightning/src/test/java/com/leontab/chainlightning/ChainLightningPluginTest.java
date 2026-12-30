package com.leontab.chainlightning;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Cow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChainLightningPluginTest {

    private ServerMock server;
    private ChainLightningPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChainLightningPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "chainlightning.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theDamageGetsSmaller() {
        List<Zombie> zombies = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            zombies.add(player.getWorld().spawn(player.getLocation().add(i * 4, 0, 0), Zombie.class));
        }
        player.getWorld().spawn(player.getLocation(), Cow.class);
        List<LivingEntity> hit = plugin.chain(player, zombies.get(0), 9);
        assertEquals(zombies.subList(0, 4), hit);
        assertEquals(14, zombies.get(1).getHealth(), 0.001);
        assertEquals(16, zombies.get(2).getHealth(), 0.001);
        assertEquals(20, zombies.get(4).getHealth(), 0.001);
    }

    @Test
    void aloneNothingJumps() {
        Zombie zombie = player.getWorld().spawn(player.getLocation(), Zombie.class);
        assertEquals(List.of(zombie), plugin.chain(player, zombie, 9));
    }
}
