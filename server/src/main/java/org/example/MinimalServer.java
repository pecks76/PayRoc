package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinimalServer {

    private static final Logger logger = LoggerFactory.getLogger(MinimalServer.class);

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        // second param "backlog" is number of connections allowed to queue. 0 uses system default
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", MinimalServer::handleStandardRequest);
        server.start();
        logger.info("Server started on port " + port);
    }

    private static void handleStandardRequest(HttpExchange exchange) throws IOException {
        logger.info("Incoming request {} {}", exchange.getRequestMethod(), exchange.getRequestURI());
        String response = "Received " + exchange.getRequestMethod();
        exchange.sendResponseHeaders(200, response.length());
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
        exchange.close();
    }
}