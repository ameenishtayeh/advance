package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.connections.Connection;
import edu.najah.cap.advance.assignments.assignment1.job.Job;

public class JobExecutor {

    public void executeJob(Job job, JobStrategy strategy, Connection connection) {
        validateParameters(job, strategy, connection);

        System.out.printf("[JobExecutor]  Starting job execution: %s (%s)%n",
                job.getName(), job.getType());

        try {
            strategy.executeJob(job, connection);

            System.out.printf("[JobExecutor]  Job completed successfully: %s%n",
                    job.getName());

        } catch (Exception e) {
            System.out.printf("[JobExecutor]  Job execution failed: %s - %s%n",
                    job.getName(), e.getMessage());

            logJobFailure(job, e);

            throw new RuntimeException(
                    String.format("Failed to execute job '%s': %s", job.getName(), e.getMessage()),
                    e
            );
        }
    }

    private void validateParameters(Job job, JobStrategy strategy, Connection connection) {
        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }

        System.out.printf("[JobExecutor] Validated parameters for job: %s, strategy: %s, connection: %s%n",
                job.getName(), strategy.getClass().getSimpleName(), connection.getId());
    }

    private void logJobFailure(Job job, Exception error) {
        System.err.printf("[JobExecutor] Failure log - Job: %s (ID: %s), Error: %s%n",
                job.getName(), job.getId(), error.getMessage());
    }

    public void executeJob(Job job, JobStrategyFactory strategyFactory, Connection connection) {
        JobStrategy strategy = strategyFactory.getStrategy(job.getType());
        executeJob(job, strategy, connection);
    }
}