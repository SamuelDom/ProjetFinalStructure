package com.transit.trip;

import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoadsTest {

    @Test
    void sameOriginAndDestinationReturnsSingleNode() {
        CityMap map = TestMaps.street();
        List<Integer> route = Roads.bfsRoute(map, 0, 0);

        assertEquals(List.of(0), route);
    }

    @Test
    void fastestRouteMatchesBfsRouteAndRespectsEndpoints() {
        CityMap map = TestMaps.street();
        int from = 0;
        int to = map.nodeCount() - 1;

        List<Integer> route = Roads.fastestRoute(map, from, to);

        assertFalse(route.isEmpty());
        assertEquals(from, route.getFirst());
        assertEquals(to, route.getLast());
        assertEquals(route, Roads.bfsRoute(map, from, to));
    }

    @Test
    void eachConsecutivePairInRouteIsConnected() {
        CityMap map = TestMaps.street();
        int from = 0;
        int to = map.nodeCount() - 1;

        List<Integer> route = Roads.bfsRoute(map, from, to);

        for (int i = 0; i < route.size() - 1; i++) {
            int current = route.get(i);
            int next = route.get(i + 1);
            boolean connected = false;
            for (int neighbor : map.neighbors(current)) {
                if (neighbor == next) {
                    connected = true;
                    break;
                }
            }
            assertTrue(connected, "Les nœuds " + current + " et " + next + " devraient être voisins");
        }
    }
}
