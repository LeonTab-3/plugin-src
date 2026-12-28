package com.leontab.clans;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

class Clan {

    final String name;
    final UUID leader;
    /** All players in the clan, including the leader. */
    final Set<UUID> members = new LinkedHashSet<>();

    Clan(String name, UUID leader) {
        this.name = name;
        this.leader = leader;
        members.add(leader);
    }
}
