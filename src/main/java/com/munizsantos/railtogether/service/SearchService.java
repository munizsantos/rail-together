package com.munizsantos.railtogether.service;

import com.munizsantos.railtogether.domain.matching.ConnectionFilter;
import com.munizsantos.railtogether.domain.matching.PairMatcher;
import com.munizsantos.railtogether.domain.model.Connection;
import com.munizsantos.railtogether.domain.model.ConnectionPair;
import com.munizsantos.railtogether.domain.model.SearchRequest;
import com.munizsantos.railtogether.domain.port.ConnectionProvider;
import java.util.List;

public class SearchService {

    private final ConnectionFilter filter = new ConnectionFilter();
    private final PairMatcher matcher = new PairMatcher();

    private final ConnectionProvider provider;
    private final double maxDetourFactor;

    SearchService(ConnectionProvider provider, double maxDetourFactor) {
        this.provider = provider;
        this.maxDetourFactor = maxDetourFactor;
    }

    public List<ConnectionPair> search(SearchRequest request) {
        List<Connection> connectionsA = findFilteredConnections(request.fromIdA(), request);
        List<Connection> connectionsB = findFilteredConnections(request.fromIdB(), request);

        return matcher.match(connectionsA, connectionsB, request.maxWaitingTime());
    }

    private List<Connection> findFilteredConnections(String fromId, SearchRequest request) {
        return filter.filter(
                provider.findConnections(
                        fromId,
                        request.toId(),
                        request.searchWindow(),
                        request.latestArrival(),
                        request.maxTransfers()),
                maxDetourFactor);
    }
}
