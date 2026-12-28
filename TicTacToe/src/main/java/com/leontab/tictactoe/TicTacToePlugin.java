package com.leontab.tictactoe;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TicTacToePlugin extends JavaPlugin implements Listener {

    private static final long REQUEST_MILLIS = 60_000;
    // The board fills the middle of a menu with three rows
    private static final int[] SLOTS = {3, 4, 5, 12, 13, 14, 21, 22, 23};

    private record Request(UUID from, long expiresAt) {
    }

    /** Both players look at the same menu. */
    private static class Game implements InventoryHolder {
        private final Player[] players;
        private final Board board = new Board();
        private final Inventory inventory = Bukkit.createInventory(this, 27, "Tic-tac-toe");
        private boolean over;

        private Game(Player first, Player second) {
            players = new Player[]{first, second};
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        private int numberOf(Player player) {
            return player.equals(players[0]) ? 1 : player.equals(players[1]) ? 2 : 0;
        }
    }

    private final Map<UUID, Request> requests = new HashMap<>(); // Key: who was challenged

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            Game game = gameOf(player);
            if (game != null) {
                game.over = true;
                player.closeInventory();
            }
        }
    }

    private static Game gameOf(Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        return top != null && top.getHolder() instanceof Game game ? game : null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can play.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("accept")) {
            accept(player);
        } else {
            challenge(player, args[0]);
        }
        return true;
    }

    private void challenge(Player player, String name) {
        Player other = Bukkit.getPlayerExact(name);
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + name + " is not online.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot play against yourself.");
        } else {
            requests.put(other.getUniqueId(),
                    new Request(player.getUniqueId(), System.currentTimeMillis() + REQUEST_MILLIS));
            player.sendMessage(ChatColor.GREEN + "You challenged " + other.getName() + ".");
            other.sendMessage(ChatColor.GOLD + player.getName()
                    + " wants to play tic-tac-toe with you. Play with /tictactoe accept");
        }
    }

    private void accept(Player player) {
        Request request = requests.remove(player.getUniqueId());
        Player other = request == null ? null : Bukkit.getPlayer(request.from());
        if (other == null || request.expiresAt() <= System.currentTimeMillis()) {
            player.sendMessage(ChatColor.RED + "Nobody challenged you.");
        } else if (gameOf(other) != null || other.isDead() || other.isSleeping()) {
            player.sendMessage(ChatColor.RED + other.getName() + " cannot play right now.");
        } else {
            Game game = new Game(other, player);
            draw(game);
            other.openInventory(game.inventory);
            player.openInventory(game.inventory);
        }
    }

    private static void draw(Game game) {
        for (int i = 0; i < SLOTS.length; i++) {
            int number = game.board.get(i);
            game.inventory.setItem(SLOTS[i], number == 0
                    ? icon(Material.WHITE_STAINED_GLASS_PANE, ChatColor.GRAY + "Free")
                    : icon(number == 1 ? Material.RED_CONCRETE : Material.BLUE_CONCRETE,
                            (number == 1 ? ChatColor.RED : ChatColor.BLUE) + game.players[number - 1].getName()));
        }
        int turn = game.board.getTurn();
        game.inventory.setItem(8, icon(turn == 1 ? Material.RED_BANNER : Material.BLUE_BANNER,
                ChatColor.YELLOW + "It is the turn of " + game.players[turn - 1].getName()));
    }

    private static ItemStack icon(Material material, String name) {
        ItemStack icon = new ItemStack(material);
        ItemMeta meta = icon.getItemMeta();
        meta.setDisplayName(name);
        icon.setItemMeta(meta);
        return icon;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Game game)) {
            return;
        }
        event.setCancelled(true);
        if (game.over || !(event.getWhoClicked() instanceof Player player)
                || game.numberOf(player) != game.board.getTurn()) {
            return;
        }
        for (int i = 0; i < SLOTS.length; i++) {
            // Slots of the player's own inventory have higher numbers than those of the menu
            if (event.getRawSlot() == SLOTS[i] && game.board.play(i)) {
                draw(game);
                checkEnd(game);
                return;
            }
        }
    }

    private void checkEnd(Game game) {
        int winner = game.board.winner();
        if (winner != 0) {
            end(game, ChatColor.GOLD + game.players[winner - 1].getName() + " won!");
        } else if (game.board.isFull()) {
            end(game, ChatColor.YELLOW + "Nobody won.");
        }
    }

    private void end(Game game, String message) {
        game.over = true;
        for (Player player : game.players) {
            player.sendMessage(message);
        }
        // A moment to look at the board. Closing it inside the event could also confuse the server.
        getServer().getScheduler().runTaskLater(this, () -> {
            for (Player player : game.players) {
                if (gameOf(player) == game) {
                    player.closeInventory();
                }
            }
        }, 40);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Game) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof Game game && !game.over) {
            end(game, ChatColor.YELLOW + event.getPlayer().getName() + " left the game.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        requests.remove(event.getPlayer().getUniqueId());
    }
}
