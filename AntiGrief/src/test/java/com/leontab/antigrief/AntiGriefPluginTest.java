package com.leontab.antigrief;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AntiGriefPluginTest {

    private ServerMock server;
    private AntiGriefPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AntiGriefPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.GRASS_BLOCK);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Entity spawn(EntityType type) {
        return player.getWorld().spawnEntity(new Location(player.getWorld(), 0, 51, 0), type);
    }

    private int destroyedBy(EntityType type) {
        EntityExplodeEvent event = new EntityExplodeEvent(spawn(type), block.getLocation(),
                new ArrayList<>(List.of(block)), 1);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled()); // It still has to hurt
        return event.blockList().size();
    }

    @Test
    void creepersDestroyNothing() {
        assertEquals(0, destroyedBy(EntityType.CREEPER));
    }

    @Test
    void protectionCanBeTurnedOff() {
        plugin.getConfig().set("protect.creeper", false);
        plugin.onEnable();
        assertEquals(1, destroyedBy(EntityType.CREEPER));
    }

    @Test
    void endermenTakeNoBlocks() {
        EntityChangeBlockEvent event = new EntityChangeBlockEvent(spawn(EntityType.ENDERMAN), block,
                Material.AIR.createBlockData());
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    private boolean canStepOn(Material type) {
        block.setType(type);
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.PHYSICAL, null, block, BlockFace.SELF);
        server.getPluginManager().callEvent(event);
        return event.useInteractedBlock() != Event.Result.DENY;
    }

    @Test
    void fieldsSurviveJumps() {
        assertFalse(canStepOn(Material.FARMLAND));
        assertTrue(canStepOn(Material.STONE_PRESSURE_PLATE));
    }
}
