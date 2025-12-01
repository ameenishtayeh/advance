package edu.najah.cap.advance.assignments.assignment1.connections;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ConnectionManager {
    private static final int MAX_CONNECTIONS = 10;
    private static final long TIMEOUT_MS = 10000;

    private final BlockingQueue<Connection> pool;
    private int activeConnections = 0;

    public ConnectionManager() {
        pool = new LinkedBlockingQueue<>(MAX_CONNECTIONS);

        for (int i = 1; i <= MAX_CONNECTIONS; i++) {
            pool.offer(new Connection("Conn-" + i));
        }
        System.out.println("[ConnectionManager] Initialized with " + MAX_CONNECTIONS + " connections");
    }

    public Connection acquire() throws InterruptedException {
        Connection connection = pool.poll(TIMEOUT_MS, TimeUnit.MILLISECONDS);

        if (connection == null) {
            throw new RuntimeException("Timeout: No connection available after " + TIMEOUT_MS + "ms");
        }

        activeConnections++;
        System.out.printf("[ConnectionManager] Acquired connection: %s (Available: %d, Active: %d)%n",
                connection.getId(), availableConnections(), activeConnections);
        return connection;
    }

    public void release(Connection connection) {
        if (connection == null) {
            System.out.println("[ConnectionManager] Warning: Attempted to release null connection");
            return;
        }

        boolean success = pool.offer(connection);
        if (success) {
            activeConnections--;
            System.out.printf("[ConnectionManager] Released connection: %s (Available: %d, Active: %d)%n",
                    connection.getId(), availableConnections(), activeConnections);
        } else {
            System.out.printf("[ConnectionManager] Warning: Could not release connection %s (pool full?)%n",
                    connection.getId());
        }
    }

    public Connection tryAcquire() {
        Connection connection = pool.poll();
        if (connection != null) {
            activeConnections++;
            System.out.printf("[ConnectionManager] Acquired connection (no wait): %s%n", connection.getId());
        }
        return connection;
    }

    public int availableConnections() {
        return pool.size();
    }

    public int maxConnections() {
        return MAX_CONNECTIONS;
    }

    public int activeConnections() {
        return activeConnections;
    }

    public void validate() {
        int available = availableConnections();
        int total = available + activeConnections;

        System.out.printf("[ConnectionManager] Validation: Total=%d, Available=%d, Active=%d, Max=%d%n",
                total, available, activeConnections, MAX_CONNECTIONS);

        if (total > MAX_CONNECTIONS) {
            System.out.println("[ConnectionManager] Warning: More connections than maximum limit!");
        }

        if (available == 0 && activeConnections < MAX_CONNECTIONS) {
            System.out.println("[ConnectionManager] Warning: No available connections but not all are active");
        }
    }
}