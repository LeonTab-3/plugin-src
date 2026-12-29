package com.leontab.servergoals;

import java.util.Locale;

record Goal(Type type, int amount) {

    enum Type {
        MINE("Mine %d stones and ores"),
        KILL("Kill %d monsters"),
        FISH("Catch %d things with a fishing rod");

        private final String text;

        Type(String text) {
            this.text = text;
        }
    }

    /** Reads a line such as "MINE 5000". Returns null if it is wrong. */
    static Goal parse(String line) {
        String[] parts = line.trim().toUpperCase(Locale.ROOT).split("\\s+");
        try {
            int amount = parts.length == 2 ? Integer.parseInt(parts[1]) : 0;
            return amount < 1 ? null : new Goal(Type.valueOf(parts[0]), amount);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, type.text, amount);
    }
}
