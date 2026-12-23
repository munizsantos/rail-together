package com.munizsantos.railtogether.domain.model;

import java.time.Instant;

public record Leg(
        String mode,
        Station from,
        Station to,
        Instant startTime,
        Instant endTime,
        Instant scheduledStartTime,
        Instant scheduledEndTime,
        String tripShortName,
        boolean cancelled,
        boolean realTime) {}
