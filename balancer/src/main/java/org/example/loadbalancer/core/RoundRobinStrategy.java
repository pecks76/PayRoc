package org.example.loadbalancer.core;

import org.example.loadbalancer.registry.BackendService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// An example of a Round Robin load balancing strategy
@Component
public class RoundRobinStrategy implements LoadBalancingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(RoundRobinStrategy.class);
    private final AtomicInteger index = new AtomicInteger(0);

    @Override
    public BackendService selectInstance(List<BackendService> instances) {
        if (instances.isEmpty()) {
            throw new IllegalStateException("No backend servers available");
        }
        int selected = Math.abs(index.getAndIncrement() % instances.size());
        logger.info("RoundRobin selected server {}", selected);
        return instances.get(selected);
    }
}
