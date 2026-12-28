package com.leontab.dailyquests;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.LivingEntityMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class DailyQuestsPluginTest {

    private ServerMock server;
    private DailyQuestsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DailyQuestsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void goToDay(int day) {
        plugin.clock = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z").plusSeconds(day * 86_400L), ZoneOffset.UTC);
    }

    // Goes to a day on which the first quest is of this type
    private Quest findQuest(Quest.Type type) {
        for (int day = 0; day < 1000; day++) {
            goToDay(day);
            if (plugin.todaysQuests().get(0).type() == type) {
                return plugin.todaysQuests().get(0);
            }
        }
        return fail("No day starts with a quest of this type");
    }

    private void mine(Quest quest, int times) {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.valueOf(quest.target()));
        for (int i = 0; i < times; i++) {
            server.getPluginManager().callEvent(new BlockBreakEvent(block, player));
        }
    }

    @Test
    void miningFinishesAQuestOnlyOnce() {
        Quest quest = findQuest(Quest.Type.MINE);
        mine(quest, quest.amount() - 1);
        assertFalse(player.getInventory().contains(quest.reward().getType()));
        mine(quest, 1);
        assertTrue(player.getInventory().containsAtLeast(quest.reward(), quest.reward().getAmount()));
        mine(quest, quest.amount());
        assertFalse(player.getInventory().containsAtLeast(quest.reward(), quest.reward().getAmount() + 1));
    }

    @Test
    void killingCountsForTheKiller() {
        Quest quest = findQuest(Quest.Type.KILL);
        LivingEntityMock mob = (LivingEntityMock) player.getWorld()
                .spawnEntity(player.getLocation(), EntityType.valueOf(quest.target()));
        mob.setKiller(player);
        server.getPluginManager().callEvent(new EntityDeathEvent(mob, new ArrayList<>(), 0));
        assertEquals(1, plugin.progressOf(player, 3)[0]);
    }

    @Test
    void newDayStartsAtZero() {
        Quest quest = findQuest(Quest.Type.MINE);
        mine(quest, 1);
        assertEquals(1, plugin.progressOf(player, 3)[0]);
        goToDay(5000);
        assertEquals(0, plugin.progressOf(player, 3)[0]);
    }

    @Test
    void questsAreTheSameAllDayAndDifferent() {
        goToDay(1);
        assertEquals(plugin.todaysQuests(), plugin.todaysQuests());
        assertEquals(3, plugin.todaysQuests().stream().distinct().count());
    }

    @Test
    void wrongLinesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> Quest.parse("KILL ZOMBIE 20 DIAMOND"));
        assertThrows(IllegalArgumentException.class, () -> Quest.parse("KILL ZOMBI 20 DIAMOND 2"));
        assertThrows(IllegalArgumentException.class, () -> Quest.parse("MINE STONEE 20 DIAMOND 2"));
        assertThrows(IllegalArgumentException.class, () -> Quest.parse("EAT BREAD 20 DIAMOND 2"));
        assertThrows(IllegalArgumentException.class, () -> Quest.parse("MINE STONE 0 DIAMOND 2"));
    }
}
