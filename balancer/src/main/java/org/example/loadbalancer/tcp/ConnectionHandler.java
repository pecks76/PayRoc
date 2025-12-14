package org.example.loadbalancer.tcp;

import org.example.loadbalancer.registry.BackendService;

import java.io.IOException;
import java.net.Socket;

public class ConnectionHandler extends Thread {
    private final Socket clientSocket;
    private final BackendService backend;

    public ConnectionHandler(Socket clientSocket, BackendService backend) {
        this.clientSocket = clientSocket;
        this.backend = backend;
    }

    @Override
    public void run() {
        try (Socket backendSocket = new Socket()) {

            backendSocket.connect(backend.getAddress());

            // TCP connections are bidirectional - both ends can send data concurrently
            // hence we need two pipes (threads) to handle this
            new Pipe(clientSocket.getInputStream(), backendSocket.getOutputStream()).start();
            new Pipe(backendSocket.getInputStream(), clientSocket.getOutputStream()).start();

        } catch (IOException e) {
            try {
                clientSocket.close();
            } catch (IOException ignored) {
                // ignore
            }
        }
    }
}
