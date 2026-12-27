package org.example.gem;

public class Gem {
    public static final int MAX_LEVEL = 3;

    private final String name;
    private int level;

    public Gem(String name, int level) {
        this.name = name;
        this.level = Math.max(1, Math.min(MAX_LEVEL, level));
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    /**
     * Raises the level by one.
     *
     * @return false if the gem already has the highest level
     */
    public boolean upgrade() {
        if (level >= MAX_LEVEL) {
            return false;
        }
        level++;
        return true;
    }
}
