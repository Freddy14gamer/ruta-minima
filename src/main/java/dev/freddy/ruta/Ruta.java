package dev.freddy.ruta;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Ruta {
    record Edge(String to, int minutes) {}
    record Step(String node, long time) {}
    record Trip(List<String> stops, long minutes) {}

    static Optional<Trip> plan(List<String> lines, String from, String to, Set<String> closed) {
        Map<String, List<Edge>> graph = new HashMap<>();
        for (String line : lines) {
            String[] f = line.split(";", -1);
            if (f.length != 3 || f[0].isBlank() || f[1].isBlank() || line.contains(":"))
                throw new IllegalArgumentException("Tramo inválido: " + line);
            int minutes = Integer.parseInt(f[2]);
            if (minutes <= 0) throw new IllegalArgumentException("Duración no positiva");
            graph.computeIfAbsent(f[1], k -> new ArrayList<>());
            var edges = graph.computeIfAbsent(f[0], k -> new ArrayList<>());
            if (!closed.contains(f[0] + ":" + f[1])) edges.add(new Edge(f[1], minutes));
        }
        if (!graph.containsKey(from) || !graph.containsKey(to)) return Optional.empty();

        var queue = new PriorityQueue<>(Comparator.comparingLong(Step::time).thenComparing(Step::node));
        Map<String, Long> times = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        queue.add(new Step(from, 0));
        times.put(from, 0L);
        while (!queue.isEmpty()) {
            var current = queue.remove();
            if (current.time != times.get(current.node)) continue;
            if (current.node.equals(to)) {
                var stops = new ArrayDeque<String>();
                for (String node = to; node != null; node = parent.get(node)) stops.addFirst(node);
                return Optional.of(new Trip(List.copyOf(stops), current.time));
            }
            for (Edge edge : graph.get(current.node)) {
                long candidate = current.time + edge.minutes;
                if (candidate < times.getOrDefault(edge.to, Long.MAX_VALUE)) {
                    times.put(edge.to, candidate);
                    parent.put(edge.to, current.node);
                    queue.add(new Step(edge.to, candidate));
                }
            }
        }
        return Optional.empty();
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 3) throw new IllegalArgumentException("archivo origen destino [A:B ...]");
        var closed = new HashSet<>(Arrays.asList(args).subList(3, args.length));
        var trip = plan(Files.readAllLines(Path.of(args[0])), args[1], args[2], closed);
        System.out.println(trip.map(t -> String.join(" → ", t.stops) + " | " + t.minutes + " min")
                .orElse("Sin ruta disponible"));
    }
}
