package com.munizsantos.railtogether.domain.matching;

import static com.munizsantos.railtogether.domain.ConnectionFixtures.connection;
import static com.munizsantos.railtogether.domain.ConnectionFixtures.leg;
import static org.assertj.core.api.Assertions.assertThat;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.ConnectionPair;
import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class PairMatcherTest {

    private static final Duration MAX_WAITING_TIME = Duration.ofMinutes(30);

    private final PairMatcher matcher = new PairMatcher();

    @Test
    void returnsEmptyListWhenOneListIsEmpty() {
        var a = arrivingAt(60);

        assertThat(matcher.match(List.of(a), List.of(), MAX_WAITING_TIME)).isEmpty();
    }

    @Test
    void buildsAllCombinationsOfBothLists() {
        var a1 = arrivingAt(80);
        var a2 = arrivingAt(75);
        var b1 = arrivingAt(60);
        var b2 = arrivingAt(70);

        assertThat(matcher.match(List.of(a1, a2), List.of(b1, b2), MAX_WAITING_TIME))
                .containsExactlyInAnyOrder(
                        new ConnectionPair(a1, b1),
                        new ConnectionPair(a1, b2),
                        new ConnectionPair(a2, b1),
                        new ConnectionPair(a2, b2));
    }

    @Test
    void returnsOnlyPairsWithinMaxWaitingTime() {
        var a1 = arrivingAt(70);
        var a2 = arrivingAt(100);
        var b1 = arrivingAt(60);
        var b2 = arrivingAt(65);

        assertThat(matcher.match(List.of(a1, a2), List.of(b1, b2), MAX_WAITING_TIME))
                .containsExactlyInAnyOrder(new ConnectionPair(a1, b1), new ConnectionPair(a1, b2));
    }

    @Test
    void includesPairWithWaitingTimeEqualToMax() {
        var a = arrivingAt(90);
        var b = arrivingAt(60);

        assertThat(matcher.match(List.of(a), List.of(b), MAX_WAITING_TIME))
                .containsExactlyInAnyOrder(new ConnectionPair(a, b));
    }

    @Test
    void fallsBackToAllPairsWhenNoneIsWithinMaxWaitingTime() {
        var a1 = arrivingAt(65);
        var a2 = arrivingAt(60);
        var b1 = arrivingAt(105);
        var b2 = arrivingAt(100);

        assertThat(matcher.match(List.of(a1, a2), List.of(b1, b2), MAX_WAITING_TIME))
                .containsExactlyInAnyOrder(
                        new ConnectionPair(a1, b1),
                        new ConnectionPair(a1, b2),
                        new ConnectionPair(a2, b1),
                        new ConnectionPair(a2, b2));
    }

    @Test
    void sortsByShortestWaitingTimeFirst() {
        var a1 = arrivingAt(80);
        var a2 = arrivingAt(75);
        var b1 = arrivingAt(60);
        var b2 = arrivingAt(70);

        assertThat(matcher.match(List.of(a1, a2), List.of(b1, b2), MAX_WAITING_TIME))
                .containsExactly(
                        new ConnectionPair(a2, b2), // 5 min
                        new ConnectionPair(a1, b2), // 10 min
                        new ConnectionPair(a2, b1), // 15 min
                        new ConnectionPair(a1, b1)); // 20 min
    }

    @Test
    void sortsByTotalDurationWhenWaitingTimeIsEqual() {
        var a = ride(0, 60);
        var bSlow = ride(0, 90);
        var bFast = ride(30, 90);

        assertThat(matcher.match(List.of(a), List.of(bSlow, bFast), MAX_WAITING_TIME))
                .containsExactly(new ConnectionPair(a, bFast), new ConnectionPair(a, bSlow));
    }

    @Test
    void returnsAtMostTenPairs() {
        var a = arrivingAt(60);
        var slowestB = arrivingAt(70);
        var connectionsB = Stream.concat(
                        Stream.of(slowestB), IntStream.range(0, 10).mapToObj(i -> arrivingAt(60 + i)))
                .toList();

        assertThat(matcher.match(List.of(a), connectionsB, MAX_WAITING_TIME))
                .hasSize(10)
                .doesNotContain(new ConnectionPair(a, slowestB));
    }

    @Test
    void returnsTenClosestPairsInFallback() {
        var slowestA = arrivingAt(150);
        var connectionsA = Stream.concat(
                        Stream.of(slowestA), IntStream.range(0, 10).mapToObj(i -> arrivingAt(100 + i)))
                .toList();
        var b = arrivingAt(60);

        assertThat(matcher.match(connectionsA, List.of(b), MAX_WAITING_TIME))
                .hasSize(10)
                .doesNotContain(new ConnectionPair(slowestA, b));
    }

    private static Connection arrivingAt(int arrival) {
        return ride(0, arrival);
    }

    private static Connection ride(int departure, int arrival) {
        return connection(leg("RE1", "A", "B", departure, arrival, false));
    }
}
