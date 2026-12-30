package com.leontab.story;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoryPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        StoryPlugin plugin = MockBukkit.load(StoryPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "story.new", true);
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theWritersTakeTurns() {
        player.performCommand("story add Once there was a pig.");
        assertEquals("§6Player writes: §fOnce there was a pig.", friend.nextMessage());
        player.nextMessage();
        player.performCommand("story add It was pink.");
        assertEquals("§cNow somebody else has to write.", player.nextMessage());
        friend.performCommand("story add It could fly.");
        player.performCommand("story book");
        ItemStack book = player.getInventory().getItem(0);
        assertEquals("Once there was a pig. It could fly. ", ((BookMeta) book.getItemMeta()).getPage(1));
    }

    @Test
    void aNewStoryBegins() {
        player.performCommand("story add One.");
        player.performCommand("story new");
        player.nextMessage();
        player.nextMessage();
        player.performCommand("story");
        assertEquals("§6The story has not begun. Write the first sentence!", player.nextMessage());
    }
}
