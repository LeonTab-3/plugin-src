package com.leontab.jobs;

import java.util.Locale;

enum Job {

    MINER("ores"),
    LUMBERJACK("logs"),
    FARMER("ripe crops"),
    HUNTER("monsters");

    final String target;

    Job(String target) {
        this.target = target;
    }

    String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Job find(String name) {
        for (Job job : values()) {
            if (job.name().equalsIgnoreCase(name)) {
                return job;
            }
        }
        return null;
    }
}
