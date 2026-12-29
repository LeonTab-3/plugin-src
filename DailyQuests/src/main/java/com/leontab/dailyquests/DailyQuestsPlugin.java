package com.leontab.dailyquests;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class DailyQuestsPlugin extends JavaPlugin implements Listener {

    private final List<Quest> allQuests = new ArrayList<>();
    private int perDay;
    // The progress is stored on the player, so the server saves it together with their inventory
    private NamespacedKey dayKey;
    private NamespacedKey progressKey;
    // The tests set this to other days
    Clock clock = Clock.systemDefaultZone();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dayKey = new NamespacedKey(this, "day");
        progressKey = new NamespacedKey(this, "progress");
        for (String line : getConfig().getStringList("quests")) {
            try {
                allQuests.add(Quest.parse(line));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Quest \"" + line + "\" in the config.yml is wrong: " + e.getMessage());
            }
        }
        perDay = Math.max(1, getConfig().getInt("per-day", 3));
        getServer().getPluginManager().registerEvents(this, this);
    }

    private long today() {
        return LocalDate.now(clock).toEpochDay();
    }

    /** The date decides the order, so everyone gets the same quests, also after a restart. */
    List<Quest> todaysQuests() {
        List<Quest> shuffled = new ArrayList<>(allQuests);
        Collections.shuffle(shuffled, new Random(today()));
        return shuffled.subList(0, Math.min(perDay, shuffled.size()));
    }

    int[] progressOf(Player player, int questCount) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        int[] progress = data.get(progressKey, PersistentDataType.INTEGER_ARRAY);
        Long day = data.get(dayKey, PersistentDataType.LONG);
        if (progress == null || day == null || day != today() || progress.length != questCount) {
            return new int[questCount];
        }
        return progress;
    }

    private void addProgress(Player player, Quest.Type type, String target) {
        List<Quest> quests = todaysQuests();
        int[] progress = progressOf(player, quests.size());
        boolean changed = false;
        for (int i = 0; i < quests.size(); i++) {
            Quest quest = quests.get(i);
            if (!quest.matches(type, target) || progress[i] >= quest.amount()) {
                continue;
            }
            progress[i]++;
            changed = true;
            if (progress[i] == quest.amount()) {
                reward(player, quest);
            }
        }
        if (changed) {
            player.getPersistentDataContainer().set(dayKey, PersistentDataType.LONG, today());
            player.getPersistentDataContainer().set(progressKey, PersistentDataType.INTEGER_ARRAY, progress);
        }
    }

    private void reward(Player player, Quest quest) {
        player.sendMessage(ChatColor.GREEN + "Quest done: " + quest.describe() + "! You get "
                + describe(quest.reward()) + ".");
        // Whatever does not fit into the inventory falls on the ground. Dead players lose what is in it.
        for (ItemStack rest : player.isDead() ? List.of(quest.reward().clone())
                : player.getInventory().addItem(quest.reward().clone()).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    private static String describe(ItemStack item) {
        return item.getAmount() + "x " + item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMine(BlockBreakEvent event) {
        // With Silk Touch the same ore could be placed and mined again and again
        if (!event.getPlayer().getInventory().getItemInMainHand().containsEnchantment(Enchantment.SILK_TOUCH)) {
            addProgress(event.getPlayer(), Quest.Type.MINE, event.getBlock().getType().name());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() != null) {
            addProgress(event.getEntity().getKiller(), Quest.Type.KILL, event.getEntity().getType().name());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() instanceof Item item) {
            addProgress(event.getPlayer(), Quest.Type.FISH, item.getItemStack().getType().name());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have quests.");
            return true;
        }
        List<Quest> quests = todaysQuests();
        int[] progress = progressOf(player, quests.size());
        player.sendMessage(ChatColor.GOLD + "Your quests for today:");
        for (int i = 0; i < quests.size(); i++) {
            Quest quest = quests.get(i);
            boolean done = progress[i] >= quest.amount();
            player.sendMessage((done ? ChatColor.GREEN + "Done: " : ChatColor.YELLOW + "" + progress[i] + "/"
                    + quest.amount() + " ") + quest.describe() + ChatColor.GRAY + " for " + describe(quest.reward()));
        }
        return true;
    }
}
