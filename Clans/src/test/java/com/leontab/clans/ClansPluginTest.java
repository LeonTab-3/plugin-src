package com.leontab.clans;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClansPluginTest {

    private ServerMock server;
    private ClansPlugin plugin;
    private PlayerMock leader;
    private PlayerMock friend;
    private PlayerMock enemy;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ClansPlugin.class);
        leader = server.addPlayer("Leader");
        friend = server.addPlayer("Friend");
        enemy = server.addPlayer("Enemy");
        leader.performCommand("clan create Wolves");
        leader.performCommand("clan invite Friend");
        friend.performCommand("clan join wolves");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canHurt(PlayerMock attacker, PlayerMock victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private static boolean canRead(PlayerMock player, String text) {
        String message;
        while ((message = player.nextMessage()) != null) {
            if (message.contains(text)) {
                return true;
            }
        }
        return false;
    }

    @Test
    void membersCannotHurtEachOther() {
        assertFalse(canHurt(leader, friend));
        assertTrue(canHurt(leader, enemy));
        assertTrue(canHurt(enemy, friend));
    }

    @Test
    void joiningNeedsAnInvitation() {
        enemy.performCommand("clan join Wolves");
        assertNull(plugin.getClan(enemy));
        friend.performCommand("clan invite Enemy"); // Not the leader
        enemy.performCommand("clan join Wolves");
        assertNull(plugin.getClan(enemy));
    }

    @Test
    void onlyTheClanReadsTheClanChat() {
        leader.performCommand("clanchat secret");
        assertTrue(canRead(friend, "secret"));
        assertFalse(canRead(enemy, "secret"));
    }

    @Test
    void membersCanLeaveAndBeKicked() {
        friend.performCommand("clan leave");
        assertNull(plugin.getClan(friend));
        leader.performCommand("clan invite Friend");
        friend.performCommand("clan join Wolves");
        assertNotNull(plugin.getClan(friend));
        leader.performCommand("clan kick friend");
        assertNull(plugin.getClan(friend));
        leader.performCommand("clan leave"); // The leader has to disband
        assertNotNull(plugin.getClan(leader));
    }

    @Test
    void disbandingRemovesEveryone() {
        friend.performCommand("clan disband");
        assertNotNull(plugin.getClan(friend));
        leader.performCommand("clan disband");
        assertNull(plugin.getClan(friend));
        assertNull(plugin.getClan(leader));
    }

    @Test
    void clansSurviveARestart() {
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals("Wolves", plugin.getClan(friend).name);
        assertEquals(leader.getUniqueId(), plugin.getClan(friend).leader);
        assertEquals(2, plugin.getClan(friend).members.size());
    }

    @Test
    void namesAreUnique() {
        enemy.performCommand("clan create WOLVES");
        assertNull(plugin.getClan(enemy));
        enemy.performCommand("clan create a.b");
        assertNull(plugin.getClan(enemy));
    }
}
