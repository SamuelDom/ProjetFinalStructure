package com.transit.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

public class EventLog {

    private final ConcurrentLinkedDeque<Event> deque;

    public EventLog() {
        deque = new ConcurrentLinkedDeque<>();
    }

    public record Event(long tick, String text) {}

    public void publish(Event event) {
        deque.addFirst(event);
    }

    /**
     * Ici, l'utilisation d'une ArrayList cause problèmes: Les évènements sont perdus et désynchronisés,
     * puisque plusieurs threads accèdent à la liste en même temps, ce qui fait que certains évènements sont répétés.
     * Une ArrayDeque peut rester non thread-safe dans ce cas-ci puisqu'à chaque fois qu'on ajoute/retire un
     * élément, l'adresse est partagée entre tous les threads et donc n'accèdent qu'à ceux qui sont à leur position.
     * */
    public List<Event> drain() {
        ArrayDeque<Event> queue = new ArrayDeque<>();
        if (!deque.isEmpty()) {
            while (queue.size() < 10 && !deque.isEmpty()) {
                queue.offer(deque.removeLast());
            }
            deque.clear();
            while (!queue.isEmpty()) {
                deque.addFirst(queue.poll());
            }
        }

        return new ArrayList<>(deque);
    }

    public ConcurrentLinkedDeque<Event> getDeque() {
        return deque;
    }
}