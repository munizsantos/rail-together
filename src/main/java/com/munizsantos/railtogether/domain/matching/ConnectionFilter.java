package com.munizsantos.railtogether.domain.matching;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.Leg;
import java.util.List;

public class ConnectionFilter {

    public List<Connection> filter(List<Connection> connections, double maxDetourFactor) {
        return removeCancelled(connections);
    }

    private List<Connection> removeCancelled(List<Connection> connections) {
        return connections.stream()
                .filter(c -> c.legs().stream().noneMatch(Leg::cancelled))
                .toList();
    }
}
