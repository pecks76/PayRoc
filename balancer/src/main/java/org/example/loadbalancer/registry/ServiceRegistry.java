package org.example.loadbalancer.registry;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ServiceRegistry {

    private static final Logger logger = LoggerFactory.getLogger(ServiceRegistry.class);
    // thread-safe list
    private final List<BackendService> backends = new CopyOnWriteArrayList<>();

    public void register(String host, int port) {
        logger.info("Registering backend on {}:{}", host, port);
        backends.add(new BackendService(new InetSocketAddress(host, port)));
    }

    public List<BackendService> getInstances() {
        return backends;
    }

    // Thread that polls the backends every 5 seconds to check their health
    @PostConstruct
    public void startHealthCheck() {
        new Thread(() -> {
            while (true) {
                for (BackendService instance : backends) {
                    try (Socket socket = new Socket()) {
                        socket.connect(instance.getAddress(), 1000); // millis
                        instance.setHealthy(true);
                    } catch (IOException e) {
                        logger.warn("Health check failed for backend {}: {}", instance.getAddress(), e.getMessage());
                        instance.setHealthy(false);
                    }
                }
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {
                }
            }
        }).start();
    }
}
