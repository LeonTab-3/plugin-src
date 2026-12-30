package com.leontab.smartspyglass;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Zombie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmartSpyglassPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SmartSpyglassPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theTextShowsEverything() {
        Zombie zombie = player.getWorld().spawn(player.getLocation(), Zombie.class);
        assertEquals("§ezombie§c ❤ 20§7 34 blocks", SmartSpyglassPlugin.text(zombie, 33.7));
        zombie.setCustomName("Bob");
        assertEquals("§eBob§c ❤ 20§7 5 blocks", SmartSpyglassPlugin.text(zombie, 5));
        assertEquals("§egrass block§7 at 3, 4, 5, 9 blocks",
                SmartSpyglassPlugin.text(player.getWorld().getBlockAt(3, 4, 5), 9));
    }

    @Test
    void itCanBeTurnedOff() {
        player.performCommand("smartspyglass");
        assertEquals("§eThe smart spyglass is off.", player.nextMessage());
    }
}
