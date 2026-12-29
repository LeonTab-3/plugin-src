package com.leontab.pets;

import org.bukkit.entity.Animals;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Panda;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Sheep;

enum Kind {
    CHICKEN(Chicken.class),
    COW(Cow.class),
    PIG(Pig.class),
    SHEEP(Sheep.class),
    RABBIT(Rabbit.class),
    CAT(Cat.class),
    FOX(Fox.class),
    PANDA(Panda.class);

    final Class<? extends Animals> type;

    Kind(Class<? extends Animals> type) {
        this.type = type;
    }

    /** Returns null if there is no such pet. */
    static Kind find(String name) {
        for (Kind kind : values()) {
            if (kind.name().equalsIgnoreCase(name)) {
                return kind;
            }
        }
        return null;
    }
}
