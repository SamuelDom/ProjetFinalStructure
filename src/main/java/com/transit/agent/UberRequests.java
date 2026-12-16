package com.transit.agent;

import com.transit.settings.Settings;
import com.transit.trip.UberRide;

import java.util.*;

/**
 * Les clients qui attendent un Uber pendant ce tick et que personne n'a encore réservés.
 *
 * <p>Reconstruit par le thread du moteur avant la phase parallèle des Uber, puis seulement lu. Plusieurs
 * Uber peuvent voir le même client : {@link Customer#tryClaim()} décide qui l'obtient.
 */
public final class UberRequests {
    private static final Comparator<Customer> FIFO_ORDER = Comparator
            .comparingLong(Customer::waitingSince)
            .thenComparingInt(Customer::id);

    private Settings.UberDispatch dispatch;
    private Deque<Customer> fifoQueue = new ArrayDeque<>();

    public UberRequests() {
        this(Settings.UberDispatch.NEAREST);
    }

    public UberRequests(Settings.UberDispatch dispatch) {
        this.dispatch = dispatch == null ? Settings.UberDispatch.NEAREST : dispatch;
    }

    public Settings.UberDispatch dispatch() {
        return dispatch;
    }
    private List<Customer> open = List.of();

    // TODO Q6 (★★) : stratégie « premier arrivé, premier servi » avec une file (ArrayDeque) — voir docs/QUESTIONS.md
    /*public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        open = requests;
    }*/

    public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        open = List.copyOf(requests);

        if (dispatch == Settings.UberDispatch.FIFO) {
            requests.sort(FIFO_ORDER);
            fifoQueue = new ArrayDeque<>(requests);
        } else {
            fifoQueue = new ArrayDeque<>();
        }
    }
    public List<Customer> open() {
        return open;
    }
    public Deque<Customer> fifoQueue() {
        return fifoQueue;
    }
}

