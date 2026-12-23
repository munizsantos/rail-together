package com.munizsantos.railtogether.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public record Connection(Instant startTime, Instant endTime, int transfers, List<Leg> legs) {
    public Duration duration() {
        return Duration.between(startTime, endTime);
    }
}
