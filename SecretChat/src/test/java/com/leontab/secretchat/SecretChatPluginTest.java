package com.leontab.secretchat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecretChatPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;
    private PlayerMock stranger;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SecretChatPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        stranger = server.addPlayer("Stranger");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyFriendsCanRead() {
        player.performCommand("secret Hello");
        assertEquals("§cFirst set a code word with /secretword <word>.", player.nextMessage());
        player.performCommand("secretword apple");
        friend.performCommand("secretword apple");
        stranger.performCommand("secretword pear");
        friend.nextMessage();
        stranger.nextMessage();
        player.performCommand("secret Meet me at 5");
        assertEquals("§3[Secret] Player: §fMeet me at 5", friend.nextMessage());
        String strange = stranger.nextMessage();
        assertEquals("§3[Secret] Player: §8" + SecretChatPlugin.encode("Meet me at 5", "apple"), strange);
        assertFalse(strange.contains("Meet"));
    }

    @Test
    void theWordCanBeForgotten() {
        assertEquals("Ifmmp 5!", SecretChatPlugin.encode("Hello 5!", "d"));
        player.performCommand("secretword apple");
        player.nextMessage();
        player.performCommand("secretword");
        assertEquals("§eYou have no code word any more.", player.nextMessage());
        player.performCommand("secret Hello");
        assertEquals("§cFirst set a code word with /secretword <word>.", player.nextMessage());
    }
}
