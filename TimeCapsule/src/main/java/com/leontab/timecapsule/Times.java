package com.leontab.timecapsule;

/** Reads and writes times such as "2d", "12h" or "30m". */
final class Times {

    private Times() {
    }

    /** Returns the milliseconds, or 0 if the text is not a time. */
    static long parse(String text) {
        if (!text.matches("[1-9][0-9]{0,4}[smhd]")) {
            return 0;
        }
        long number = Long.parseLong(text.substring(0, text.length() - 1));
        return number * switch (text.charAt(text.length() - 1)) {
            case 's' -> 1000L;
            case 'm' -> 60_000L;
            case 'h' -> 3_600_000L;
            default -> 86_400_000L;
        };
    }

    static String format(long millis) {
        long seconds = Math.max(0, millis + 999) / 1000;
        if (seconds < 60) {
            return seconds + "s";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + "m";
        }
        long hours = minutes / 60;
        return hours < 24 ? hours + "h " + minutes % 60 + "m" : hours / 24 + "d " + hours % 24 + "h";
    }
}
