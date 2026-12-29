package com.leontab.claims;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClaimsPluginTest {

    private ServerMock server;
    private ClaimsPlugin plugin;
    private PlayerMock owner;
    private PlayerMock other;
    private Block inside;
    private Block outside;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ClaimsPlugin.class);
        owner = server.addPlayer("Owner");
        other = server.addPlayer("Other");
        inside = owner.getWorld().getBlockAt(15, 50, 5);
        outside = owner.getWorld().getBlockAt(16, 50, 5);
        owner.setLocation(inside.getLocation());
        other.setLocation(inside.getLocation());
        owner.performCommand("claim");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canBreak(PlayerMock player, Block block) {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void onlyTheOwnerBuildsInTheClaim() {
        assertTrue(canBreak(owner, inside));
        assertFalse(canBreak(other, inside));
        assertTrue(canBreak(other, outside));
    }

    @Test
    void trustCanBeGivenAndTaken() {
        owner.performCommand("claim trust Other");
        assertTrue(canBreak(other, inside));
        owner.performCommand("claim untrust Other");
        assertFalse(canBreak(other, inside));
    }

    @Test
    void claimsSurviveARestart() {
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertTrue(canBreak(owner, inside));
        assertFalse(canBreak(other, inside));
    }

    @Test
    void nobodyTakesOrRemovesTheClaimOfAnother() {
        other.performCommand("claim");
        other.performCommand("unclaim");
        assertFalse(canBreak(other, inside));
        owner.performCommand("unclaim");
        assertTrue(canBreak(other, inside));
    }

    @Test
    void numberOfChunksIsLimited() {
        for (int i = 1; i < 12; i++) {
            owner.setLocation(new Location(owner.getWorld(), i * 16, 50, 5));
            owner.performCommand("claim");
        }
        assertFalse(canBreak(other, owner.getWorld().getBlockAt(8 * 16, 50, 5)));
        assertTrue(canBreak(other, owner.getWorld().getBlockAt(9 * 16, 50, 5)));
    }

    @Test
    void strangersCannotOpenChestsButCanEat() {
        inside.setType(Material.CHEST);
        PlayerInteractEvent event = new PlayerInteractEvent(other, Action.RIGHT_CLICK_BLOCK,
                new ItemStack(Material.BREAD), inside, BlockFace.UP);
        server.getPluginManager().callEvent(event);
        assertEquals(Event.Result.DENY, event.useInteractedBlock());
        assertNotEquals(Event.Result.DENY, event.useItemInHand());

        PlayerInteractEvent hoe = new PlayerInteractEvent(other, Action.RIGHT_CLICK_BLOCK,
                new ItemStack(Material.IRON_HOE), inside, BlockFace.UP);
        server.getPluginManager().callEvent(hoe);
        assertEquals(Event.Result.DENY, hoe.useItemInHand());
    }

    @Test
    void animalsAreProtected() {
        Entity cow = owner.getWorld().spawnEntity(inside.getLocation(), EntityType.COW);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(other, cow,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void explosionsAndLavaStayOutside() {
        BlockExplodeEvent explosion = new BlockExplodeEvent(outside, new ArrayList<>(List.of(inside, outside)), 1);
        server.getPluginManager().callEvent(explosion);
        assertEquals(List.of(outside), explosion.blockList());

        BlockFromToEvent flow = new BlockFromToEvent(outside, inside);
        server.getPluginManager().callEvent(flow);
        assertTrue(flow.isCancelled());
        BlockFromToEvent back = new BlockFromToEvent(inside, outside);
        server.getPluginManager().callEvent(back);
        assertFalse(back.isCancelled());
    }

    @Test
    void aDamagedFileIsKept() throws IOException {
        plugin.getDataFolder().mkdirs();
        Files.writeString(new File(plugin.getDataFolder(), "claims.yml").toPath(), "a: [broken");
        plugin.onEnable();
        String[] kept = plugin.getDataFolder().list((folder, name) -> name.startsWith("claims.yml.broken-"));
        assertEquals(1, kept.length);
    }

    @Test
    void slimesCanBeFought() {
        Entity slime = owner.getWorld().spawnEntity(inside.getLocation(), EntityType.SLIME);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(other, slime,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }

    @Test
    void minecartsAreProtected() {
        Vehicle minecart = (Vehicle) owner.getWorld().spawnEntity(inside.getLocation(), EntityType.MINECART_CHEST);
        VehicleDamageEvent stranger = new VehicleDamageEvent(minecart, other, 5);
        server.getPluginManager().callEvent(stranger);
        assertTrue(stranger.isCancelled());
        VehicleDamageEvent own = new VehicleDamageEvent(minecart, owner, 5);
        server.getPluginManager().callEvent(own);
        assertFalse(own.isCancelled());
    }
}
