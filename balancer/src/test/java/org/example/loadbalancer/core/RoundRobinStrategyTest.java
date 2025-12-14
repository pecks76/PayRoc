package org.example.loadbalancer.core;

import org.example.loadbalancer.registry.BackendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoundRobinStrategyTest {

    private RoundRobinStrategy strategy;
    private BackendService b1;
    private BackendService b2;
    private BackendService b3;

    @BeforeEach
    void setUp() {
        strategy = new RoundRobinStrategy();

        b1 = new BackendService(new InetSocketAddress("localhost", 8080));
        b2 = new BackendService(new InetSocketAddress("127.0.0.1", 8081));
        b3 = new BackendService(new InetSocketAddress("192.168.1.100", 8082));
    }

    @Test
    void testRoundRobinOrder() {
        List<BackendService> backends = List.of(b1, b2, b3);

        assertEquals(b1, strategy.selectInstance(backends));
        assertEquals(b2, strategy.selectInstance(backends));
        assertEquals(b3, strategy.selectInstance(backends));
        assertEquals(b1, strategy.selectInstance(backends), "Should wrap around to first backend");
        assertEquals(b2, strategy.selectInstance(backends));
    }

    @Test
    void testEmptyListThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                strategy.selectInstance(List.of())
        );
        assertEquals("No backend servers available", ex.getMessage());
    }
}
