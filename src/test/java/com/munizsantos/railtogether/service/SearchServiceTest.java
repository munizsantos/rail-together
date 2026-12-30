package com.munizsantos.railtogether.service;

import static com.munizsantos.railtogether.domain.ConnectionFixtures.connection;
import static com.munizsantos.railtogether.domain.ConnectionFixtures.leg;
import static org.assertj.core.api.Assertions.assertThat;

import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.ConnectionPair;
import com.munizsantos.railtogether.domain.model.SearchRequest;
import com.munizsantos.railtogether.domain.port.ConnectionProvider;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class SearchServiceTest {

    private record Call(String fromId, String toId, Duration searchWindow, Instant latestArrival, int maxTransfers) {}

    private final List<Call> calls = new ArrayList<>();

    private final Map<String, List<Connection>> byFromId = new HashMap<>();

    private final ConnectionProvider fakeProvider = (fromId, toId, searchWindow, latestArrival, maxTransfers) -> {
        calls.add(new Call(fromId, toId, searchWindow, latestArrival, maxTransfers));

        return byFromId.getOrDefault(fromId, List.of());
    };

    private final SearchService service = new SearchService(fakeProvider, 1.3);

    private final SearchRequest request = new SearchRequest(
            "A", "B", "D", Instant.parse("2026-12-08T13:00:00Z"), Duration.ofMinutes(30), 1, Duration.ofHours(1));

    @Test
    void returnsPairOfConnectionsFromBothStartStations() {
        var fromA = connection(leg("ICE 1", "A", "D", 0, 120, false));
        var fromB = connection(leg("ICE 2", "B", "D", 0, 140, false));

        byFromId.put("A", List.of(fromA));
        byFromId.put("B", List.of(fromB));

        assertThat(service.search(request)).isEqualTo(List.of(new ConnectionPair(fromA, fromB)));
    }

    @Test
    void returnsEmptyListWhenOneListIsEmpty() {
        var fromA = connection(leg("ICE 1", "A", "D", 0, 120, false));
        byFromId.put("A", List.of(fromA));

        assertThat(service.search(request)).isEmpty();
    }

    @Test
    void removesConnectionWithCancelledLeg() {
        var fromA = connection(leg("ICE 1", "A", "C", 0, 30, false), leg("ICE 2", "C", "D", 30, 120, true));
        var fromB = connection(leg("ICE 3", "B", "D", 0, 140, false));

        byFromId.put("A", List.of(fromA));
        byFromId.put("B", List.of(fromB));

        assertThat(service.search(request)).isEmpty();
    }

    @Test
    void removesConnectionExceedingDetourFactor() {
        var fromA = connection(leg("ICE 1", "A", "D", 30, 120, false));
        var fromASlow = connection(leg("ICE 2", "A", "D", 0, 140, false));
        var fromB = connection(leg("ICE 3", "B", "D", 30, 120, false));

        byFromId.put("A", List.of(fromA, fromASlow));
        byFromId.put("B", List.of(fromB));

        assertThat(service.search(request)).isEqualTo(List.of(new ConnectionPair(fromA, fromB)));
    }

    @Test
    void returnsOnlyPairsWithinMaxWaitingTime() {
        var fromA = connection(leg("ICE 1", "A", "D", 30, 120, false));
        var fromBWithinLimit = connection(leg("ICE 2", "B", "D", 35, 125, false)); // 5 Min. Wartezeit
        var fromBOverLimit = connection(leg("ICE 3", "B", "D", 50, 140, false)); // 20 Min. Wartezeit

        byFromId.put("A", List.of(fromA));
        byFromId.put("B", List.of(fromBWithinLimit, fromBOverLimit));

        var shortWaitRequest = new SearchRequest(
                "A", "B", "D", Instant.parse("2026-12-08T13:00:00Z"), Duration.ofMinutes(10), 1, Duration.ofHours(1));

        assertThat(service.search(shortWaitRequest)).containsExactly(new ConnectionPair(fromA, fromBWithinLimit));
    }

    @Test
    void keepsSlowerConnectionWithHigherDetourFactor() {
        var fromA = connection(leg("ICE 1", "A", "D", 30, 120, false));
        var fromASlow = connection(leg("ICE 2", "A", "D", 0, 140, false));
        var fromB = connection(leg("ICE 3", "B", "D", 30, 120, false));

        byFromId.put("A", List.of(fromA, fromASlow));
        byFromId.put("B", List.of(fromB));

        assertThat(new SearchService(fakeProvider, 2.0).search(request))
                .isEqualTo(List.of(new ConnectionPair(fromA, fromB), new ConnectionPair(fromASlow, fromB)));
    }

    @Test
    void passesRequestValuesToProvider() {
        service.search(new SearchRequest(
                "Amsterdam",
                "München",
                "Köln",
                Instant.parse("2026-12-08T14:00:00Z"),
                Duration.ofMinutes(60),
                2,
                Duration.ofHours(2)));

        assertThat(calls)
                .containsExactly(
                        new Call("Amsterdam", "Köln", Duration.ofHours(2), Instant.parse("2026-12-08T14:00:00Z"), 2),
                        new Call("München", "Köln", Duration.ofHours(2), Instant.parse("2026-12-08T14:00:00Z"), 2));
    }
}
