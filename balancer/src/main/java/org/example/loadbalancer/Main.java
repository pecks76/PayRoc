package org.example.loadbalancer;

import org.example.loadbalancer.registry.ServiceRegistry;
import org.example.loadbalancer.tcp.Proxy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Main implements CommandLineRunner {

    private final Proxy server;
    private final ServiceRegistry registry;

    public Main(Proxy server, ServiceRegistry registry) {
        this.server = server;
        this.registry = registry;
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        initBackends();
        server.start();
    }

    public void initBackends() {
        String backendsEnv = System.getenv("BACKENDS");
        int port = Integer.parseInt(
                System.getenv().getOrDefault("BACKEND_PORT", "8080")
        );

        if (backendsEnv == null || backendsEnv.isBlank()) {
            throw new IllegalStateException("BACKENDS env var not set");
        }

        for (String backend : backendsEnv.split(",")) {
            registry.register(backend.trim(), port);
        }
    }
}