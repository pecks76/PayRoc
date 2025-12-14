package org.example.loadbalancer.registry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceRegistryTest {

    private ServiceRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ServiceRegistry();
    }

    @Test
    void testRegisterAndGetInstances() {
        registry.register("localhost", 8080);
        registry.register("127.0.0.1", 9090);

        List<BackendService> instances = registry.getInstances();
        assertEquals(2, instances.size(), "Registry should contain two backends");

        InetSocketAddress first = instances.get(0).getAddress();
        InetSocketAddress second = instances.get(1).getAddress();

        assertEquals("localhost", first.getHostString());
        assertEquals(8080, first.getPort());

        assertEquals("127.0.0.1", second.getHostString());
        assertEquals(9090, second.getPort());
    }

    @Test
    void testDefaultHealthStatus() {
        registry.register("localhost", 8080);

        BackendService instance = registry.getInstances().get(0);
        assertTrue(instance.isHealthy(), "New backend should default to healthy");
    }
}
