package com.transit.engine;

import com.transit.agent.VehicleView;

import java.util.List;

/**
 * Calcule l'occupation globale des bus et identifie le bus le plus chargé
 * à partir d'une liste immuable de {@link VehicleView} en un seul passage.
 */
final class BusLoad {

    record Result(double averageOccupancy, String busiestBus) {
    }

    private BusLoad() {
    }

    static Result compute(List<VehicleView> vehicles) {
        long totalPassengers = 0;
        long totalCapacity = 0;
        double bestRatio = -1.0;
        int bestPassengers = -1;
        String busiestBus = null;

        for (VehicleView v : vehicles) {
            if (v.kind() != VehicleView.Kind.BUS) {
                continue;
            }
            int passengers = v.passengers();
            int capacity = v.capacity();
            if (capacity <= 0) {
                continue;
            }

            totalPassengers += passengers;
            totalCapacity += capacity;

            double ratio = (double) passengers / capacity;
            if (ratio > bestRatio || (Double.compare(ratio, bestRatio) == 0 && passengers > bestPassengers)) {
                bestRatio = ratio;
                bestPassengers = passengers;
                busiestBus = v.id() + " (" + passengers + "/" + capacity + ")";
            }
        }

        double averageOccupancy = totalCapacity == 0 ? 0.0 : (double) totalPassengers / totalCapacity;
        return new Result(averageOccupancy, busiestBus);
    }
}