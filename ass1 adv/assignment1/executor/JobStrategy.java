package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.connections.Connection;
import edu.najah.cap.advance.assignments.assignment1.job.Job;

public interface JobStrategy {

    void executeJob(Job job, Connection connection) throws Exception;

    default String getStrategyName() {
        return this.getClass().getSimpleName();
    }
}