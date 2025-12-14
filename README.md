# TCP Load Balancer

## Overview
This project implements a **layer 4 (transport layer) TCP load balancer** in Java. It distributes incoming TCP connections to multiple backend servers using a **round-robin strategy**.

Because it operates at **layer 4**, the load balancer simply forwards bytes between clients and backends, without inspecting or modifying the application payload. This makes it compatible with **any TCP-based protocol** such as HTTP, WebSocket, or custom protocols.

## Dependencies
- Docker
- Docker Compose
- Java 21
- Maven

## How It Works

### Bidirectional Communication
- TCP connections are **full-duplex**, meaning data flows both ways between client and backend.
- Each direction is handled by a dedicated thread (`Pipe`) to ensure smooth communication:
    1. Client → Backend
    2. Backend → Client

### Load Balancing Strategy
- Uses **round-robin** to distribute connections evenly:
    - Each new connection is forwarded to the next healthy backend in order.
    - Unhealthy backends are skipped automatically.
- Thread-safe implementation ensures correct selection under concurrent connections.

### Health Checks
- Each backend is monitored via **TCP socket checks**.
- Health checks run in a **separate background thread**, so normal traffic is not blocked.
- Unhealthy backends are temporarily skipped until they become reachable again.

### Threads
- **Two threads per connection** for bidirectional data flow.
- **One background thread** for health checks.
- Thread-safe structures (`CopyOnWriteArrayList`, `AtomicInteger`) are used to prevent concurrency issues.

## Building and Running
1. Clone the repository:

`git clone <repository-url>`

`cd <repository-directory>`
    
2. Build the project using Maven from the top level:

`mvn clean package`

3. Start the services with Docker Compose:

`docker-compose up --build`

4. Test connectivity, e.g., with nc:

`nc localhost 9001`

## Manual Testing - Stopping and Restarting a Server

1. Start the services:

`docker-compose up --build`

2. Identify one of the backend server containers:

`docker ps`

3. Stop the server:

`docker stop <container_id>`
The load balancer logs will indicate that the server is down.

4. Send a request to the load balancer:

`nc localhost 9001`
The load balancer should route the request to an active backend.

5. Restart the stopped server:

`docker start <container_id>`

6. Send more requests to verify the load balancer recognizes the server is back online.

7. To stop all services:

`docker-compose down`