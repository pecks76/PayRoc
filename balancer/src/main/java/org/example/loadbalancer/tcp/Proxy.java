package org.example.loadbalancer.tcp;

import org.example.loadbalancer.core.LoadBalancer;
import org.example.loadbalancer.registry.BackendService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class Proxy {

    private static final Logger logger = LoggerFactory.getLogger(Proxy.class);
    private final LoadBalancer loadBalancer;
    private final int listenPort = 9000;

    public Proxy(LoadBalancer loadBalancer) {
        this.loadBalancer = loadBalancer;
    }

    public void start() {
        new Thread(this::runServer).start();
    }

    private void runServer() {
        try (ServerSocket serverSocket = new ServerSocket(listenPort)) {
            logger.info("Proxy started, listening on port {}", listenPort);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                logger.info("Proxy accepted connection");
                BackendService backend = loadBalancer.resolve();
                new ConnectionHandler(clientSocket, backend).start();
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to start Proxy", e);
        }
    }
}
