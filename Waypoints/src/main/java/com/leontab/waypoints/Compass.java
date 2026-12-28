package com.leontab.waypoints;

final class Compass {

    // Clockwise, beginning with straight ahead
    private static final String ARROWS = "⬆⬈➡⬊⬇⬋⬅⬉";

    private Compass() {
    }

    /**
     * Picks the arrow for a goal that is this far away.
     *
     * @param yaw where the player looks. 0 is south (+z), 90 is west (-x).
     */
    static char arrow(double distanceX, double distanceZ, float yaw) {
        double goal = Math.toDegrees(Math.atan2(-distanceX, distanceZ));
        double turn = goal - yaw;
        return ARROWS.charAt(Math.floorMod(Math.round(turn / 45), 8));
    }
}
