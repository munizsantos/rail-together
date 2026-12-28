package com.munizsantos.railtogether.domain.model;

import java.time.Duration;

public record ConnectionPair(Connection connectionA, Connection connectionB) {
    public Duration totalDuration() {
        return connectionA.duration().plus(connectionB.duration());
    }

    public Duration waitingTime() {
        return Duration.between(connectionA.endTime(), connectionB.endTime()).abs();
    }
}
