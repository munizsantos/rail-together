package com.munizsantos.railtogether.domain.matching;

import static org.assertj.core.api.Assertions.assertThat;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.Leg;
import com.munizsantos.railtogether.domain.model.Station;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConnectionFilterTest {

    private final ConnectionFilter filter = new ConnectionFilter();

    private static final Instant BASE_TIME = Instant.parse("2026-12-08T10:00:00Z");
    private static final double MAX_DETOUR_FACTOR = 1.3;

    @Test
    void returnsEmptyListForEmptyInput() {
        assertThat(filter.filter(List.of(), MAX_DETOUR_FACTOR)).isEmpty();
    }

    @Test
    void connectionWithOneCancelledLegIsRemoved() {
        var cancelled = connection(leg("RE1", "A", "B", 0, 60, false), leg("RE2", "B", "C", 70, 100, true));
        var active = connection(leg("RE1", "A", "B", 0, 60, false));

        assertThat(filter.filter(List.of(cancelled, active), MAX_DETOUR_FACTOR)).containsExactly(active);
    }

    @Test
    void keepsOnlyFirstOfDuplicateConnections() {
        var first = connection(leg("RE1", "A", "B", 0, 60, false));
        var second = connection(delayed(leg("RE1", "A", "B", 0, 60, false)));

        assertThat(filter.filter(List.of(first, second), MAX_DETOUR_FACTOR)).containsExactly(first);
    }

    @Test
    void keepsSecondDuplicateIfFirstIsCancelled() {
        var first = connection(leg("RE1", "A", "B", 0, 60, true));
        var second = connection(delayed(leg("RE1", "A", "B", 0, 60, false)));

        assertThat(filter.filter(List.of(first, second), MAX_DETOUR_FACTOR)).containsExactly(second);
    }

    @Test
    void keepsBothConnectionsIfDestinationDiffers() {
        var toB = connection(leg("RE1", "A", "B", 0, 60, false));
        var toC = connection(leg("RE1", "A", "C", 0, 60, false));

        assertThat(filter.filter(List.of(toB, toC), MAX_DETOUR_FACTOR)).containsExactly(toB, toC);
    }

    @Test
    void removesConnectionExceedingDetourFactor() {
        var fastest = connection(leg("RE1", "A", "B", 0, 60, false));
        var tooSlow = connection(leg("RE2", "A", "B", 0, 180, false));

        assertThat(filter.filter(List.of(tooSlow, fastest), MAX_DETOUR_FACTOR)).containsExactly(fastest);
    }

    @Test
    void keepsConnectionExactlyAtDetourLimit() {
        var fastest = connection(leg("RE1", "A", "B", 0, 60, false));
        var slow = connection(leg("RE2", "A", "B", 0, 78, false));

        assertThat(filter.filter(List.of(slow, fastest), MAX_DETOUR_FACTOR)).containsExactly(slow, fastest);
    }

    @Test
    void ignoresCancelledConnectionWhenDeterminingFastest() {
        var cancelled = connection(leg("RE1", "A", "B", 0, 60, true));
        var active = connection(leg("RE2", "A", "B", 0, 90, false));

        assertThat(filter.filter(List.of(cancelled, active), MAX_DETOUR_FACTOR)).containsExactly(active);
    }

    private Station station(String name) {
        return new Station(name.toLowerCase(), name, 0, 0, null);
    }

    private Leg leg(String tripShortName, String from, String to, int startMinutes, int endMinutes, boolean cancelled) {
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

    private Connection connection(Leg... legs) {
        Instant startTime = legs[0].startTime();
        Instant endTime = legs[legs.length - 1].endTime();
        return new Connection(startTime, endTime, legs.length - 1, List.of(legs));
    }

    private Leg delayed(Leg leg) {
        return new Leg(
                leg.mode(),
                leg.from(),
                leg.to(),
                leg.startTime().plus(Duration.ofMinutes(15)),
                leg.endTime().plus(Duration.ofMinutes(15)),
                leg.scheduledStartTime(),
                leg.scheduledEndTime(),
                leg.tripShortName(),
                leg.cancelled(),
                leg.realTime());
    }
}
