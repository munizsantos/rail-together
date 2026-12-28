package com.munizsantos.railtogether.domain.model;

import static com.munizsantos.railtogether.domain.ConnectionFixtures.connection;
import static com.munizsantos.railtogether.domain.ConnectionFixtures.leg;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class ConnectionPairTest {

    @Test
    void totalDurationIsSumOfBothConnections() {
        var connectionA = connection(leg("RE1", "A", "B", 0, 60, false));
        var connectionB = connection(leg("RE2", "C", "B", 0, 120, false));
        var pair = new ConnectionPair(connectionA, connectionB);

        assertThat(pair.totalDuration()).isEqualTo(Duration.ofMinutes(180));
    }

    @Test
    void waitingTimeWhenAArrivesFirst() {
        var connectionA = connection(leg("RE1", "A", "B", 10, 70, false));
        var connectionB = connection(leg("RE2", "C", "B", 0, 100, false));
        var pair = new ConnectionPair(connectionA, connectionB);

        assertThat(pair.waitingTime()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    void waitingTimeIsPositiveWhenBArrivesFirst() {
        var connectionA = connection(leg("RE1", "A", "B", 0, 90, false));
        var connectionB = connection(leg("RE2", "C", "B", 60, 120, false));
        var pair = new ConnectionPair(connectionA, connectionB);

        assertThat(pair.waitingTime()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    void waitingTimeIsZeroWhenBothArriveAtSameTime() {
        var connectionA = connection(leg("RE1", "A", "B", 10, 60, false));
        var connectionB = connection(leg("RE2", "C", "B", 0, 60, false));
        var pair = new ConnectionPair(connectionA, connectionB);

        assertThat(pair.waitingTime()).isEqualTo(Duration.ZERO);
    }
}
