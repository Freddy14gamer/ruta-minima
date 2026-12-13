package dev.freddy.ruta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.nio.file.*;

class RutaTest {
    final List<String> streets = List.of("A;C;12","A;B;2","B;C;4","B;A;1");

    @Test void findsFasterIndirectPath() {
        assertEquals(new Ruta.Trip(List.of("A","B","C"),6), Ruta.plan(streets,"A","C",Set.of()).orElseThrow());
    }

    @Test void avoidsClosures() {
        assertEquals(12, Ruta.plan(streets,"A","C",Set.of("B:C")).orElseThrow().minutes());
    }

    @Test void respectsOneWay() {
        assertTrue(Ruta.plan(streets,"C","A",Set.of()).isEmpty());
    }

    @Test void invalidWeight() {
        assertThrows(IllegalArgumentException.class, () -> Ruta.plan(List.of("A;B;-1"),"A","B",Set.of()));
    }
}
