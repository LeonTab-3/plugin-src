package com.leontab.safezones;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SafeZonesPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock guest;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SafeZonesPlugin plugin = MockBukkit.load(SafeZonesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "safezones.manage", true);
        player.addAttachment(plugin, "safezones.build", true);
        guest = server.addPlayer("Guest");
        player.teleport(new Location(player.getWorld(), 0, 5, 0));
        player.performCommand("safezone create spawn 20");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canBreak(PlayerMock who, int x) {
        BlockBreakEvent event = new BlockBreakEvent(who.getWorld().getBlockAt(x, 4, 0), who);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private boolean canHit() {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, guest,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void onlyTheTeamBuildsInside() {
        assertFalse(canBreak(guest, 20));
        assertTrue(canBreak(guest, 22));
        assertTrue(canBreak(player, 0));
    }

    @Test
    void thingsCanBeAllowedAgain() {
        guest.teleport(new Location(player.getWorld(), 5, 5, 0));
        assertFalse(canHit());
        player.performCommand("safezone toggle spawn pvp");
        assertTrue(canHit());
        assertFalse(canBreak(guest, 0));
        player.performCommand("safezone toggle spawn pvp");
        assertFalse(canHit());
        player.performCommand("safezone delete spawn");
        assertTrue(canHit());
        assertTrue(canBreak(guest, 0));
    }

    @Test
    void explodingBedsBreakNothing() {
        Block inside = player.getWorld().getBlockAt(0, 4, 0);
        Block outside = player.getWorld().getBlockAt(40, 4, 0);
        BlockExplodeEvent event = new BlockExplodeEvent(outside, new ArrayList<>(List.of(inside, outside)), 1);
        server.getPluginManager().callEvent(event);
        assertEquals(List.of(outside), event.blockList());
    }
}
