package com.leontab.story;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class StoryPlugin extends JavaPlugin {

    private DataFile data; // "story": sentences, "last": uuid of the writer, "old.<time>": finished stories

    @Override
    public void onEnable() {
        data = new DataFile(this, "stories.yml");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can write the story.");
            return true;
        }
        List<String> story = data.yaml.getStringList("story");
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (args.length == 0) {
            player.sendMessage(ChatColor.GOLD + (story.isEmpty() ? "The story has not begun. Write the first sentence!"
                    : "The story so far:"));
            story.subList(Math.max(0, story.size() - 5), story.size())
                    .forEach(sentence -> player.sendMessage(ChatColor.WHITE + sentence));
        } else if (action.equals("add") && args.length > 1) {
            add(player, story, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
        } else if (action.equals("book") && args.length == 1) {
            Items.give(player, book(story));
            player.sendMessage(ChatColor.GREEN + "Here is the book.");
        } else if (action.equals("new") && args.length == 1 && player.hasPermission("story.new")) {
            data.yaml.set("old." + System.currentTimeMillis(), story);
            data.yaml.set("story", null);
            data.yaml.set("last", null);
            data.save();
            getServer().broadcastMessage(ChatColor.GOLD + "A new story begins! /story add <sentence>");
        } else {
            return false;
        }
        return true;
    }

    private void add(Player player, List<String> story, String sentence) {
        if (player.getUniqueId().toString().equals(data.yaml.getString("last"))) {
            player.sendMessage(ChatColor.RED + "Now somebody else has to write.");
        } else if (sentence.length() > 120) {
            player.sendMessage(ChatColor.RED + "This sentence is too long.");
        } else {
            story.add(sentence);
            data.yaml.set("story", story);
            data.yaml.set("last", player.getUniqueId().toString());
            data.save();
            getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " writes: " + ChatColor.WHITE + sentence);
        }
    }

    private static ItemStack book(List<String> story) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        meta.setTitle("Our story");
        meta.setAuthor("Everybody");
        StringBuilder page = new StringBuilder();
        for (String sentence : story) {
            if (page.length() + sentence.length() > 200 && !page.isEmpty()) {
                meta.addPage(page.toString());
                page.setLength(0);
            }
            page.append(sentence).append(' ');
        }
        meta.addPage(page.toString());
        book.setItemMeta(meta);
        return book;
    }
}
