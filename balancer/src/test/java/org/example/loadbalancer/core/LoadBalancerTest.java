package org.example.loadbalancer.core;

import org.example.loadbalancer.registry.BackendService;
import org.example.loadbalancer.registry.ServiceRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadBalancerTest {

    private LoadBalancer loadBalancer;
    private ServiceRegistry registry;
    private LoadBalancingStrategy strategy;

    @BeforeEach
    void setUp() {
        registry = new ServiceRegistry();

        // Simple round-robin or stub strategy for testing
        strategy = new LoadBalancingStrategy() {
            private int index = 0;
            @Override
            public BackendService selectInstance(List<BackendService> instances) {
                BackendService selected = instances.get(index % instances.size());
                index++;
                return selected;
            }
        };

        loadBalancer = new LoadBalancer(strategy, registry);
    }

    @Test
    void testResolveReturnsHealthyBackend() {
        BackendService b1 = new BackendService(new InetSocketAddress("localhost", 8080));
        BackendService b2 = new BackendService(new InetSocketAddress("127.0.0.1", 8081));

        registry.getInstances().addAll(List.of(b1, b2));

        BackendService first = loadBalancer.resolve();
        BackendService second = loadBalancer.resolve();

        assertNotNull(first);
        assertNotNull(second);

        // Should pick backends in round-robin order
        assertEquals("localhost", first.getAddress().getHostString());
        assertEquals("127.0.0.1", second.getAddress().getHostString());
    }

    @Test
    void testResolveSkipsUnhealthyBackend() {
        BackendService healthy = new BackendService(new InetSocketAddress("localhost", 8080));
        BackendService unhealthy = new BackendService(new InetSocketAddress("127.0.0.1", 8081));
        unhealthy.setHealthy(false);

        registry.getInstances().addAll(List.of(unhealthy, healthy));

        BackendService selected = loadBalancer.resolve();

        // Should skip unhealthy backend
        assertEquals("localhost", selected.getAddress().getHostString());
    }

    @Test
    void testResolveReturnsNullIfNoHealthy() {
        BackendService unhealthy1 = new BackendService(new InetSocketAddress("localhost", 8080));
        BackendService unhealthy2 = new BackendService(new InetSocketAddress("127.0.0.1", 8081));
        unhealthy1.setHealthy(false);
        unhealthy2.setHealthy(false);

        registry.getInstances().addAll(List.of(unhealthy1, unhealthy2));

        BackendService selected = loadBalancer.resolve();
        assertNull(selected, "LoadBalancer should return null if no healthy backends");
    }
}
