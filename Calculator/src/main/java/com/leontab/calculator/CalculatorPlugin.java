package com.leontab.calculator;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalculatorPlugin extends JavaPlugin {

    /** Reads the text from left to right. Every method takes what belongs to it. */
    private static class Reader {

        private final String text;
        private int place;

        Reader(String text) {
            this.text = text;
        }

        private boolean takes(char sign) {
            if (place < text.length() && text.charAt(place) == sign) {
                place++;
                return true;
            }
            return false;
        }

        double sum() {
            double value = product();
            while (true) {
                if (takes('+')) {
                    value += product();
                } else if (takes('-')) {
                    value -= product();
                } else {
                    return value;
                }
            }
        }

        private double product() {
            double value = signed();
            while (true) {
                if (takes('*')) {
                    value *= signed();
                } else if (takes('/')) {
                    value /= signed();
                } else if (takes('%')) {
                    value %= signed();
                } else {
                    return value;
                }
            }
        }

        private double signed() {
            return takes('-') ? -signed() : power();
        }

        private double power() {
            double value = number();
            return takes('^') ? Math.pow(value, signed()) : value;
        }

        private double number() {
            if (takes('(')) {
                double value = sum();
                if (!takes(')')) {
                    throw new IllegalArgumentException("A bracket is missing");
                }
                return value;
            }
            int begin = place;
            while (place < text.length() && (Character.isDigit(text.charAt(place)) || text.charAt(place) == '.')) {
                place++;
            }
            return Double.parseDouble(text.substring(begin, place));
        }
    }

    /** Returns NaN if the text makes no sense. */
    static double calculate(String text) {
        String clean = text.toLowerCase(Locale.ROOT).replace(',', '.').replaceAll("\\s*double chests?", "*3456")
                .replaceAll("\\s*chests?", "*1728").replaceAll("\\s*stacks?", "*64").replace('x', '*')
                .replaceAll("\\s", "");
        if (clean.length() > 200) {
            return Double.NaN;
        }
        try {
            Reader reader = new Reader(clean);
            double value = reader.sum();
            return reader.place == clean.length() ? value : Double.NaN;
        } catch (IllegalArgumentException e) {
            return Double.NaN;
        }
    }

    static String format(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    static String stacks(long value) {
        List<String> parts = new ArrayList<>();
        long chests = value / 1728;
        long stacks = value % 1728 / 64;
        if (chests > 0) {
            parts.add(chests + (chests == 1 ? " chest" : " chests"));
        }
        if (stacks > 0) {
            parts.add(stacks + (stacks == 1 ? " stack" : " stacks"));
        }
        if (value % 64 > 0) {
            parts.add(String.valueOf(value % 64));
        }
        return String.join(" + ", parts);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }
        double value = calculate(String.join(" ", args));
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            sender.sendMessage(ChatColor.RED + "I do not understand this.");
            return true;
        }
        boolean isAmount = value > 64 && value < 1e12 && value == Math.floor(value);
        sender.sendMessage(ChatColor.GREEN + "= " + format(value)
                + (isAmount ? ChatColor.GRAY + " (" + stacks((long) value) + ")" : ""));
        return true;
    }
}
