package com.munizsantos.railtogether.domain.matching;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.ConnectionPair;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PairMatcher {

    private static final int MAX_PAIR_RESULT = 10;

    private static final Comparator<ConnectionPair> BY_WAITING_THEN_DURATION =
            Comparator.comparing(ConnectionPair::waitingTime).thenComparing(ConnectionPair::totalDuration);

    public List<ConnectionPair> match(
            List<Connection> connectionsA, List<Connection> connectionsB, Duration maxWaitingTime) {
        List<ConnectionPair> allPairs = buildPairs(connectionsA, connectionsB);
        List<ConnectionPair> filtered = allPairs.stream()
                .filter(pair -> pair.waitingTime().compareTo(maxWaitingTime) <= 0)
                .toList();
        List<ConnectionPair> candidates = filtered.isEmpty() ? allPairs : filtered;

        return candidates.stream()
                .sorted(BY_WAITING_THEN_DURATION)
                .limit(MAX_PAIR_RESULT)
                .toList();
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
