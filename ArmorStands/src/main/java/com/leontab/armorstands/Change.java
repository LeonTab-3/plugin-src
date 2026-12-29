package com.leontab.armorstands;

import org.bukkit.entity.ArmorStand;
import org.bukkit.util.EulerAngle;

import java.util.function.Consumer;

/** Everything that can be done to an armor stand. */
enum Change {
    ARMS(stand -> stand.setArms(!stand.hasArms())),
    SMALL(stand -> stand.setSmall(!stand.isSmall())),
    PLATE(stand -> stand.setBasePlate(!stand.hasBasePlate())),
    INVISIBLE(stand -> stand.setVisible(!stand.isVisible())),
    WAVE(stand -> pose(stand, angle(-10, 0, -10), angle(-160, 0, 30), EulerAngle.ZERO, EulerAngle.ZERO)),
    SALUTE(stand -> pose(stand, angle(0, 0, -5), angle(-125, -45, 0), EulerAngle.ZERO, EulerAngle.ZERO)),
    POINT(stand -> pose(stand, angle(0, 0, -5), angle(-90, 0, 0), EulerAngle.ZERO, EulerAngle.ZERO)),
    SIT(stand -> pose(stand, angle(-30, 0, -5), angle(-30, 0, 5), angle(-90, -10, 0), angle(-90, 10, 0))),
    RESET(Change::reset);

    private final Consumer<ArmorStand> action;

    Change(Consumer<ArmorStand> action) {
        this.action = action;
    }

    void apply(ArmorStand stand) {
        action.accept(stand);
    }

    /** Returns null if there is no such change. */
    static Change find(String name) {
        for (Change change : values()) {
            if (change.name().equalsIgnoreCase(name)) {
                return change;
            }
        }
        return null;
    }

    private static EulerAngle angle(double x, double y, double z) {
        return new EulerAngle(Math.toRadians(x), Math.toRadians(y), Math.toRadians(z));
    }

    private static void pose(ArmorStand stand, EulerAngle leftArm, EulerAngle rightArm, EulerAngle leftLeg,
            EulerAngle rightLeg) {
        stand.setArms(true); // Without them nobody would see the pose
        stand.setLeftArmPose(leftArm);
        stand.setRightArmPose(rightArm);
        stand.setLeftLegPose(leftLeg);
        stand.setRightLegPose(rightLeg);
    }

    /** Makes it look like a new armor stand. */
    private static void reset(ArmorStand stand) {
        pose(stand, angle(-10, 0, -10), angle(-15, 0, 10), angle(-1, 0, -1), angle(1, 0, 1));
        stand.setArms(false);
        stand.setSmall(false);
        stand.setBasePlate(true);
        stand.setVisible(true);
        stand.setCustomName(null);
        stand.setCustomNameVisible(false);
    }
}
