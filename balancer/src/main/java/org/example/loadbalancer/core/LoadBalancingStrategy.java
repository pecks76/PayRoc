package org.example.loadbalancer.core;

import org.example.loadbalancer.registry.BackendService;

import java.util.List;

// Interface in case you want to extend in future with different strategies
public interface LoadBalancingStrategy {
    BackendService selectInstance(List<BackendService> instances);
}
