package org.example.loadbalancer.core;

import org.example.loadbalancer.registry.BackendService;
import org.example.loadbalancer.registry.ServiceRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadBalancerIntegrationTest {

    private ServiceRegistry registry;
    private LoadBalancer loadBalancer;
    private LoadBalancingStrategy strategy;

    // Dummy backend servers
    private ServerSocket backend1;
    private ServerSocket backend2;

    @BeforeEach
    void setUp() throws IOException {
        registry = new ServiceRegistry();

        // Use real RoundRobinStrategy
        strategy = new RoundRobinStrategy();
        loadBalancer = new LoadBalancer(strategy, registry);

        // Start dummy backend servers on random ports
        backend1 = new ServerSocket(0); // 0 = assign random free port
        backend2 = new ServerSocket(0);

        registry.getInstances().addAll(List.of(
                new BackendService(new InetSocketAddress("localhost", backend1.getLocalPort())),
                new BackendService(new InetSocketAddress("localhost", backend2.getLocalPort()))
        ));
    }

    @AfterEach
    void tearDown() throws IOException {
        backend1.close();
        backend2.close();
    }

    @Test
    void testResolveSelectsHealthyBackend() {
        BackendService selected1 = loadBalancer.resolve();
        BackendService selected2 = loadBalancer.resolve();

        assertNotNull(selected1);
        assertNotNull(selected2);

        // Round-robin should alternate
        assertNotEquals(selected1, selected2);
    }

    @Test
    void testResolveSkipsUnhealthyBackend() {
        BackendService b1 = registry.getInstances().get(0);
        b1.setHealthy(false);

        BackendService selected = loadBalancer.resolve();
        assertEquals(registry.getInstances().get(1), selected);
    }

    @Test
    void testResolveSkipsBackendWhenItBecomesUnhealthy() {
        BackendService b1 = registry.getInstances().get(0);
        BackendService b2 = registry.getInstances().get(1);

        // Initially both healthy
        b1.setHealthy(true);
        b2.setHealthy(true);

        // Round-robin first selection
        BackendService first = loadBalancer.resolve();
        assertEquals(b1, first);

        // Now simulate failure of b1
        b1.setHealthy(false);

        BackendService second = loadBalancer.resolve();
        // b1 is unhealthy, should select b2
        assertEquals(b2, second);
    }

}
