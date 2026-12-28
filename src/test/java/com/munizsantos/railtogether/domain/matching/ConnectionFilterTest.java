package com.munizsantos.railtogether.domain.matching;

import static com.munizsantos.railtogether.domain.ConnectionFixtures.connection;
import static com.munizsantos.railtogether.domain.ConnectionFixtures.leg;
import static org.assertj.core.api.Assertions.assertThat;

import com.munizsantos.railtogether.domain.model.Leg;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConnectionFilterTest {

    private final ConnectionFilter filter = new ConnectionFilter();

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
