package com.leontab.killassist;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KillAssistPluginTest {

    private ServerMock server;
    private KillAssistPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(KillAssistPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void bigHelpersCount() {
        UUID victim = player.getUniqueId();
        UUID killer = UUID.randomUUID();
        UUID helper = UUID.randomUUID();
        UUID small = UUID.randomUUID();
        plugin.remember(victim, helper, 8, 1000);
        plugin.remember(victim, small, 2, 2000);
        plugin.remember(victim, killer, 10, 3000);
        assertEquals(Set.of(helper), plugin.helpers(victim, killer, 4000));
        assertEquals(Set.of(helper, killer), plugin.helpers(victim, null, 4000));
        assertEquals(Set.of(), plugin.helpers(victim, killer, 23_500));
    }

    @Test
    void theHelperGetsExperience() {
        PlayerMock helper = server.addPlayer();
        plugin.remember(player.getUniqueId(), helper.getUniqueId(), 5, System.currentTimeMillis());
        server.getPluginManager().callEvent(new PlayerDeathEvent(player, new ArrayList<>(), 0, 0, 0, 0, "died"));
        assertEquals("§aYou helped to kill Player.", helper.nextMessage());
        assertTrue(helper.getLevel() > 0 || helper.getExp() > 0);
    }
}
