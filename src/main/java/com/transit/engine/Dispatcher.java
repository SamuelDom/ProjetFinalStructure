package com.transit.engine;

import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.agent.UberRequests;
import com.transit.model.CityMap;
import com.transit.model.Node;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Apparie globalement les Uber libres et les clients en attente via une {@link PriorityQueue}
 * triée par distance, en limitant chaque Uber à ses {@value #NEAREST_PER_UBER} clients plus proches.
 */
final class Dispatcher {

    static final int NEAREST_PER_UBER = 10;

    private record CandidatePair(Uber uber, Customer customer, double distance) {
    }

    private static final Comparator<CandidatePair> BY_DISTANCE =
            Comparator.comparingDouble(CandidatePair::distance);

    private Dispatcher() {
    }

    static void dispatch(CityMap map, List<Uber> ubers, UberRequests requests) {
        List<Customer> openRequests = requests.open();
        if (openRequests.isEmpty()) {
            return;
        }

        PriorityQueue<CandidatePair> queue = new PriorityQueue<>(BY_DISTANCE);
        for (Uber uber : ubers) {
            if (!uber.isFree()) {
                continue;
            }
            Node origin = map.node(uber.targetNode());
            List<CandidatePair> nearest = openRequests.stream()
                    .filter(c -> c.state() == Customer.State.WAITING)
                    .map(c -> new CandidatePair(uber, c, origin.distanceTo(map.node(c.currentRide().from()))))
                    .sorted(BY_DISTANCE)
                    .limit(NEAREST_PER_UBER)
                    .toList();
            queue.addAll(nearest);
        }

        Set<Customer> assignedCustomers = new HashSet<>();
        while (!queue.isEmpty()) {
            CandidatePair pair = queue.poll();
            if (!pair.uber().isFree() || assignedCustomers.contains(pair.customer())) {
                continue;
            }
            if (pair.uber().accept(pair.customer())) {
                assignedCustomers.add(pair.customer());
            }
        }
    }
}