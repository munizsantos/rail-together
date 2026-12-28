package com.munizsantos.railtogether.domain;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.Leg;
import com.munizsantos.railtogether.domain.model.Station;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class ConnectionFixtures {

    private static final Instant BASE_TIME = Instant.parse("2026-12-08T10:00:00Z");

    private ConnectionFixtures() {}

    public static Station station(String name) {
        return new Station(name.toLowerCase(), name, 0, 0, null);
    }

    public static Leg leg(
            String tripShortName, String from, String to, int startMinutes, int endMinutes, boolean cancelled) {
        Instant startTime = BASE_TIME.plus(Duration.ofMinutes(startMinutes));
        Instant endTime = BASE_TIME.plus(Duration.ofMinutes(endMinutes));
        return new Leg(
                "RAIL",
                station(from),
                station(to),
                startTime,
                endTime,
                startTime,
                endTime,
                tripShortName,
                cancelled,
                false);
    }

    public static Connection connection(Leg... legs) {
        Instant startTime = legs[0].startTime();
        Instant endTime = legs[legs.length - 1].endTime();
        return new Connection(startTime, endTime, legs.length - 1, List.of(legs));
    }
}
