package com.leontab.rockpaperscissors;

enum Choice {
    ROCK, PAPER, SCISSORS;

    /** Every choice beats the one before it. */
    boolean beats(Choice other) {
        return ordinal() == (other.ordinal() + 1) % 3;
    }

    /** Returns null for unknown words. */
    static Choice of(String text) {
        for (Choice choice : values()) {
            if (choice.name().equalsIgnoreCase(text)) {
                return choice;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
