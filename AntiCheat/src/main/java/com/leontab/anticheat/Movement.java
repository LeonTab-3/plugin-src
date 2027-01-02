package com.leontab.anticheat;

import org.bukkit.Location;
import org.bukkit.Material;

/** Watches the way of one player. The client sends one step for every tick, so lag does not change the numbers. */
class Movement {

    private static final int STEPS = 20;
    /** After this many steps in the air everybody has to be below the place where they jumped. */
    private static final int MAX_AIR_STEPS = 25;

    Location safePlace; // The last place on the ground
    long freeUntil;
    private int airSteps;
    private boolean bouncing;
    private int iceSteps;
    private int steps;
    private double way;

    void reset() {
        airSteps = 0;
        steps = 0;
        way = 0;
    }

    /** Someone who was moved high up may fall for a long time, so the last ground does not count anymore. */
    void forget() {
        reset();
        safePlace = null;
    }

    /** Returns the name of the check that failed, or null. */
    String check(Location from, Location to, double maxSpeed) {
        Material ground = groundBelow(to);
        if (ground != null) {
            airSteps = 0;
            safePlace = from.clone();
            bouncing = ground == Material.SLIME_BLOCK || ground.name().endsWith("_BED");
            // Ice is slippery, and Soul Speed makes players fast
            boolean isFast = ground.name().endsWith("ICE") || ground.name().startsWith("SOUL_");
            iceSteps = isFast ? 60 : Math.max(0, iceSteps - 1);
        } else {
            airSteps++;
            if (!bouncing && safePlace != null && airSteps > MAX_AIR_STEPS && to.getY() > safePlace.getY() - 1) {
                return "fly";
            }
        }
        double x = to.getX() - from.getX();
        double z = to.getZ() - from.getZ();
        way += Math.sqrt(x * x + z * z);
        steps++;
        if (steps < STEPS) {
            return null;
        }
        boolean tooFast = way > maxSpeed * (iceSteps > 0 ? 2 : 1);
        steps = 0;
        way = 0;
        return tooFast ? "speed" : null;
    }

    /** Returns a block that carries the player, also water and ladders, or null in the air. */
    private static Material groundBelow(Location place) {
        for (double y : new double[]{-0.6, 0, 1}) {
            for (double x : new double[]{-0.4, 0.4}) {
                for (double z : new double[]{-0.4, 0.4}) {
                    Material type = place.clone().add(x, y, z).getBlock().getType();
                    if (!type.isAir()) {
                        return type;
                    }
                }
            }
        }
        return null;
    }
}
