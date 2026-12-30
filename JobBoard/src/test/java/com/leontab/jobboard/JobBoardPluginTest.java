package com.leontab.jobboard;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JobBoardPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock worker;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(JobBoardPlugin.class);
        player = server.addPlayer("Player");
        worker = server.addPlayer("Worker");
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
        player.performCommand("jobboard offer 6 Build a wall");
        player.nextMessage();
        worker.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theWorkerIsPaid() {
        assertEquals(4, Diamonds.count(player));
        player.performCommand("jobboard pay 1");
        assertEquals("§cNobody works on it.", player.nextMessage());
        worker.performCommand("jobboard take 1");
        assertEquals("§aGood luck! Player pays you afterwards.", worker.nextMessage());
        assertEquals("§6Worker takes your job: Build a wall", player.nextMessage());
        player.performCommand("jobboard cancel 1");
        assertEquals("§cSomebody is working on it.", player.nextMessage());
        player.performCommand("jobboard pay 1");
        assertEquals(6, Diamonds.count(worker));
    }

    @Test
    void aFreeJobCanBeCancelled() {
        worker.performCommand("jobboard cancel 1");
        assertEquals("§cThis is not your job.", worker.nextMessage());
        worker.performCommand("jobboard take 1");
        worker.performCommand("jobboard leave 1");
        player.performCommand("jobboard cancel 1");
        assertEquals(10, Diamonds.count(player));
    }

    @Test
    void offlineWorkersGetItLater() {
        worker.performCommand("jobboard take 1");
        worker.disconnect();
        player.performCommand("jobboard pay 1");
        worker.reconnect();
        assertEquals(6, Diamonds.count(worker));
    }
}
