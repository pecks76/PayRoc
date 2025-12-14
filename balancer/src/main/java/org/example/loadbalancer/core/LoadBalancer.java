package org.example.loadbalancer.core;

import org.example.loadbalancer.registry.BackendService;
import org.example.loadbalancer.registry.ServiceRegistry;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Holds the load balancing strategy and the service registry
@Component
public class LoadBalancer {

    private static final Logger logger = LoggerFactory.getLogger(LoadBalancer.class);
    private final LoadBalancingStrategy strategy;
    private final ServiceRegistry registry;

    public LoadBalancer(LoadBalancingStrategy strategy, ServiceRegistry registry) {
        this.strategy = strategy;
        this.registry = registry;
    }

    public BackendService resolve() {
        var healthyInstances = registry.getInstances().stream()
                .filter(BackendService::isHealthy)
                .toList();

        if (healthyInstances.isEmpty()) {
            logger.error("LoadBalancer: found no healthy backends!");
            return null;
        }

        return strategy.selectInstance(healthyInstances);
    }
}
