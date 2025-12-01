package edu.najah.cap.advance.assignments.assignment1.connections;

public class DefaultConnectionFactory implements IConnectionFactory {

    @Override
    public Connection createConnection(String id) {
        return new Connection(id);
    }

    @Override
    public Connection createConnection() {
        return new Connection("Default-" + System.currentTimeMillis());
    }
}