package com.leontab.ladderdrop;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LadderDropPluginTest {

    private ServerMock server;
    private LadderDropPlugin plugin;
    private PlayerMock player;
    private Block ladder;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LadderDropPlugin.class);
        player = server.addPlayer("Player");
        ladder = player.getWorld().getBlockAt(5, 20, 5);
        ladder.setType(Material.LADDER);
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyAirIsFilled() {
        ladder.getRelative(BlockFace.DOWN).setType(Material.STONE);
        ItemStack item = new ItemStack(Material.LADDER, 10);
        assertEquals(0, plugin.extend(player, ladder, item));
        assertEquals(10, item.getAmount());
        assertEquals(Material.STONE, player.getWorld().getBlockAt(5, 19, 5).getType());
    }

    @Test
    void withoutSneakingNothingHappens() {
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                new ItemStack(Material.LADDER), ladder, BlockFace.NORTH, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertNotEquals(Event.Result.DENY, event.useInteractedBlock());
    }
}
