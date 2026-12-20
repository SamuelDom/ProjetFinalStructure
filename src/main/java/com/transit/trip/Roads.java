package com.transit.trip;

import com.transit.model.CityMap;

import java.util.*;

/**
 * Rouler sur le réseau routier (les Uber). Chaque tronçon coûte une minute simulée.
 */
public final class Roads {

    private Roads() {
    }

    // TODO Q14 (★★★) : trouver la route par un parcours en largeur (BFS) au lieu de Dijkstra — voir docs/QUESTIONS.md
    /** @return les nœuds de {@code from} à {@code to}, les deux inclus (le réseau est connexe) */
    public static List<Integer> fastestRoute(CityMap map, int from, int to) {
        return bfsRoute(map, from, to);
    }

    static List<Integer> bfsRoute(CityMap map, int from, int to) {
        if (from == to) {
            return List.of(from);
        }

        int[] previous = new int[map.nodeCount()];
        Arrays.fill(previous, -1);
        previous[from] = from;

        Deque<Integer> queue = new ArrayDeque<>();
        queue.addLast(from);

        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            for (int next : map.neighbors(current)) {
                if (previous[next] != -1) {
                    continue;
                }
                previous[next] = current;
                if (next == to) {
                    return reconstructPath(previous, from, to);
                }
                queue.addLast(next);
            }
        }
        throw new IllegalArgumentException("Aucun chemin entre " + from + " et " + to);
    }

    private static List<Integer> reconstructPath(int[] previous, int from, int to) {
        List<Integer> path = new ArrayList<>();
        for (int node = to; node != from; node = previous[node]) {
            path.add(node);
        }
        path.add(from);
        Collections.reverse(path);
        return path;
    }
}



