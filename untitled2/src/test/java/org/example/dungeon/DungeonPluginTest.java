package org.example.dungeon;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DungeonPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DungeonPlugin.class);
        player = server.addPlayer("Player");
        player.setOp(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void expect(String text) {
        for (String message = player.nextMessage(); message != null; message = player.nextMessage()) {
            if (message.equals(text)) {
                return;
            }
        }
        fail("Nobody heard " + text);
    }

    @Test
    void theCountdownRuns() {
        player.performCommand("dungeon start");
        server.getScheduler().performTicks(2);
        expect("§8[§cDungeon§8] §aDungeon is starting in §7§n5m§a!");
        player.performCommand("dungeon start");
        expect("The countdown is already running.");
        server.getScheduler().performTicks(299 * 20);
        expect("§8[§cDungeon§8] §aDungeon is starting in §7§n1s§a!");
        server.getScheduler().performTicks(20);
        expect("§8[§cDungeon§8] §aDungeon has started!");
    }

    @Test
    void itCanStartAtOnce() {
        player.performCommand("dungeon forcestart");
        expect("No countdown is running. Use /dungeon start first.");
        player.performCommand("dungeon start");
        player.performCommand("dungeon forcestart");
        expect("§8[§cDungeon§8] §aDungeon has been forcibly started by Player!");
        player.performCommand("dungeon forcestart");
        expect("No countdown is running. Use /dungeon start first.");
    }
}
