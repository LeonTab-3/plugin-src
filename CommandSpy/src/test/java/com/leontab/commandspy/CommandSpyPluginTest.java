package com.leontab.commandspy;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandSpyPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        CommandSpyPlugin plugin = MockBukkit.load(CommandSpyPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "commandspy.use", true);
        player.addAttachment(plugin, "commandspy.hidden", true);
        other = server.addPlayer("Other");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void use(String command) {
        server.getPluginManager().callEvent(new PlayerCommandPreprocessEvent(other, command));
    }

    @Test
    void theTeamSeesCommands() {
        use("/home");
        assertNull(player.nextMessage());
        player.performCommand("commandspy");
        player.nextMessage();
        use("/home base");
        assertEquals("§7Other: /home base", player.nextMessage());
        assertNull(other.nextMessage());
    }

    @Test
    void privateCommandsStayPrivate() {
        player.performCommand("commandspy");
        player.nextMessage();
        use("/minecraft:TELL Steve secret");
        use("/login 1234");
        assertNull(player.nextMessage());
    }
}
