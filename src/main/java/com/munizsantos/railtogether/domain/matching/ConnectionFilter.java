package com.munizsantos.railtogether.domain.matching;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.Leg;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalLong;
import java.util.Set;

public class ConnectionFilter {

    public List<Connection> filter(List<Connection> connections, double maxDetourFactor) {
        List<Connection> active = removeCancelled(connections);
        List<Connection> unique = removeDuplicates(active);
        return removeDetours(unique, maxDetourFactor);
    }

    private List<Connection> removeCancelled(List<Connection> connections) {
        return connections.stream()
                .filter(c -> c.legs().stream().noneMatch(Leg::cancelled))
                .toList();
    }

    private List<Connection> removeDuplicates(List<Connection> connections) {
        Set<List<LegKey>> seenKeys = new HashSet<>();
        List<Connection> result = new ArrayList<>();

        for (Connection connection : connections) {
            if (seenKeys.add(keyOf(connection))) {
                result.add(connection);
            }
        }

        return result;
    }

    private List<Connection> removeDetours(List<Connection> connections, double maxDetourFactor) {
        OptionalLong fastest =
                connections.stream().mapToLong(c -> c.duration().toSeconds()).min();

        if (fastest.isEmpty()) {
            return List.of();
        }

        double maxSeconds = fastest.getAsLong() * maxDetourFactor;

        return connections.stream()
                .filter(c -> c.duration().toSeconds() <= maxSeconds)
                .toList();
    }

    private record LegKey(String tripShortName, Instant scheduledStartTime, String fromName, String toName) {}

    private List<LegKey> keyOf(Connection connection) {
        return connection.legs().stream()
                .map(leg -> new LegKey(
                        leg.tripShortName(),
                        leg.scheduledStartTime(),
                        leg.from().name(),
                        leg.to().name()))
                .toList();
    }
}
