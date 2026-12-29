package com.munizsantos.railtogether.domain.matching;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.ConnectionPair;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class PairMatcher {

    public List<ConnectionPair> match(
            List<Connection> connectionsA, List<Connection> connectionsB, Duration maxWaitingTime) {
        List<ConnectionPair> allPairs = buildPairs(connectionsA, connectionsB);
        List<ConnectionPair> filtered = allPairs.stream()
                .filter(connectionPair -> connectionPair.waitingTime().compareTo(maxWaitingTime) <= 0)
                .toList();

        return filtered.isEmpty() ? allPairs : filtered;
    }

    private List<ConnectionPair> buildPairs(List<Connection> connectionsA, List<Connection> connectionsB) {
        List<ConnectionPair> result = new ArrayList<>();

        for (Connection connectionA : connectionsA) {
            for (Connection connectionB : connectionsB) {
                result.add(new ConnectionPair(connectionA, connectionB));
            }
        }

        return result;
    }
}
