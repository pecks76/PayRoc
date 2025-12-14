package org.example.loadbalancer.registry;

import java.net.InetSocketAddress;

// Represents a backend service with health status
public class BackendService {
    private final InetSocketAddress address;
    private volatile boolean healthy = true;

    public BackendService(InetSocketAddress address) {
        this.address = address;
    }

    public InetSocketAddress getAddress() { return address; }
    public boolean isHealthy() { return healthy; }
    public void setHealthy(boolean healthy) { this.healthy = healthy; }
}
