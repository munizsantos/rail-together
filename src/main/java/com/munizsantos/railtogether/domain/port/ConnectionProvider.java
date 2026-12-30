package com.munizsantos.railtogether.domain.port;

import com.munizsantos.railtogether.domain.model.Connection;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public interface ConnectionProvider {
    /**
     * Returns only connections with endTime <= latestArrival
     * and endTime >= latestArrival - searchWindow.
     * If there is no match, returns an empty list, never null.
     */
    List<Connection> findConnections(
            String fromId, String toId, Duration searchWindow, Instant latestArrival, int maxTransfers);
}
