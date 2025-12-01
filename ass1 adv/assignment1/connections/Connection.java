package edu.najah.cap.advance.assignments.assignment1.connections;

public class Connection {
    private final String id;

    public Connection(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void executeQuery(String query) {
        System.out.printf("[Conn %s] Executing query: %s%n", id, query);
    }

    @Override
    public String toString() {
        return "Connection{id='" + id + "'}";
    }
}