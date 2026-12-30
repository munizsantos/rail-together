package com.munizsantos.railtogether.domain.model;

import java.time.Duration;
import java.time.Instant;

public record SearchRequest(
        String fromIdA,
        String fromIdB,
        String toId,
        Instant latestArrival,
        Duration maxWaitingTime,
        int maxTransfers,
        Duration searchWindow) {}
