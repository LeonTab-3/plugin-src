package com.leontab.slotmachine;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlotMachinePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Machine machine;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SlotMachinePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("slotmachine");
        machine = (Machine) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void threeEqualPicturesWin() {
        machine.play(player, new int[]{3, 3, 3});
        assertTrue(player.getInventory().contains(Material.DIAMOND, 50));
        server.getScheduler().performTicks(30);
        assertEquals("§aYou win 50 diamonds!", player.nextMessage());
    }

    @Test
    void twoAreNotEnough() {
        machine.play(player, new int[]{3, 3, 2});
        server.getScheduler().performTicks(30);
        assertEquals("§7Nothing this time.", player.nextMessage());
        assertFalse(player.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void aRoundCostsADiamond() {
        machine.click(player, 22, false);
        assertEquals("§cYou need 1 diamonds.", player.nextMessage());
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 1));
        machine.click(player, 22, false);
        server.getScheduler().performTicks(30);
        assertNotNull(player.nextMessage());
    }

    @Test
    void theServerWinsInTheLongRun() {
        int paid = 0;
        int[] prizes = {3, 6, 15, 50};
        for (int i = 0; i < 200_000; i++) {
            int first = Machine.turnWheel();
            if (first == Machine.turnWheel() && first == Machine.turnWheel()) {
                paid += prizes[first];
            }
        }
        assertTrue(paid > 80_000 && paid < 180_000, "paid: " + paid);
    }
}
