package edu.najah.cap.advance.assignments.assignment1.connections;

public interface IConnectionFactory {
    Connection createConnection(String id);
    default Connection createConnection() {
        return createConnection("AutoGen-" + System.currentTimeMillis());
    }
}