package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.connections.ConnectionManager;
import edu.najah.cap.advance.assignments.assignment1.connections.Connection;
import edu.najah.cap.advance.assignments.assignment1.job.Job;
import edu.najah.cap.advance.assignments.assignment1.model.User;
import edu.najah.cap.advance.assignments.assignment1.Security.PermissionProvider;
public class JobExecutorProxy {

    private final JobExecutor executor;
    private final ConnectionManager connectionManager;
    private final PermissionProvider permissionProvider;
    private final JobStrategyFactory strategyFactory;

    public JobExecutorProxy(JobExecutor executor,
                            ConnectionManager connectionManager,
                            PermissionProvider permissionProvider,
                            JobStrategyFactory strategyFactory) {
        validateDependencies(executor, connectionManager, permissionProvider, strategyFactory);

        this.executor = executor;
        this.connectionManager = connectionManager;
        this.permissionProvider = permissionProvider;
        this.strategyFactory = strategyFactory;

        System.out.println("[JobExecutorProxy]  Proxy initialized successfully");
    }

    public void executeJob(Job job, User user) {
        validateJobAndUser(job, user);

        long startTime = System.currentTimeMillis();
        printJobHeader(job, user);

        try {
            if (!checkPermissions(job, user)) {
                return;
            }

            JobStrategy strategy = strategyFactory.getStrategy(job.getType());

            Connection connection = acquireConnection();

            executeWithMonitoring(job, strategy, connection);

            releaseConnection(connection);

            logJobSuccess(job, startTime);

        } catch (Exception e) {
            handleJobFailure(job, e, startTime);
            throw new RuntimeException("Job execution failed: " + e.getMessage(), e);
        }
    }
    private void validateDependencies(JobExecutor executor,
                                      ConnectionManager connectionManager,
                                      PermissionProvider permissionProvider,
                                      JobStrategyFactory strategyFactory) {
        if (executor == null) {
            throw new IllegalArgumentException("JobExecutor cannot be null");
        }
        if (connectionManager == null) {
            throw new IllegalArgumentException("ConnectionManager cannot be null");
        }
        if (permissionProvider == null) {
            throw new IllegalArgumentException("PermissionProvider cannot be null");
        }
        if (strategyFactory == null) {
            throw new IllegalArgumentException("JobStrategyFactory cannot be null");
        }
    }

    private void validateJobAndUser(Job job, User user) {
        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        System.out.printf("[JobExecutorProxy] Validating job '%s' for user '%s'%n",
                job.getName(), user.getName());
    }

    private void printJobHeader(Job job, User user) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("[JobExecutorProxy] JOB EXECUTION STARTED");
        System.out.println("[JobExecutorProxy] Job ID: " + job.getId());
        System.out.println("[JobExecutorProxy] Job Name: " + job.getName());
        System.out.println("[JobExecutorProxy] Job Type: " + job.getType());
        System.out.println("[JobExecutorProxy] Requested By: " + user.getName());
        System.out.println("[JobExecutorProxy] User Type: " + user.getType());
        System.out.println("=".repeat(60));
    }

    private boolean checkPermissions(Job job, User user) {
        System.out.println("[JobExecutorProxy]  Checking permissions...");

        boolean hasPermission = permissionProvider.hasPermission(user.getType(), job.getType());

        if (hasPermission) {
            System.out.printf("[JobExecutorProxy]  Permission granted: %s can execute %s jobs%n",
                    user.getName(), job.getType());
            return true;
        } else {
            System.out.printf("[JobExecutorProxy]  Permission denied: %s cannot execute %s jobs%n",
                    user.getName(), job.getType());
            System.out.println("[JobExecutorProxy]  Job execution blocked due to insufficient permissions");
            return false;
        }
    }

    private Connection acquireConnection() throws InterruptedException {
        System.out.println("[JobExecutorProxy]  Acquiring database connection...");

        Connection connection = connectionManager.acquire();

        System.out.printf("[JobExecutorProxy]  Connection acquired: %s (Available: %d)%n",
                connection.getId(), connectionManager.availableConnections());

        return connection;
    }

    private void executeWithMonitoring(Job job, JobStrategy strategy, Connection connection) {
        System.out.println("[JobExecutorProxy] ⚡ Executing job with monitoring...");

        long executionStart = System.currentTimeMillis();
        executor.executeJob(job, strategy, connection);
        long executionEnd = System.currentTimeMillis();

        System.out.printf("[JobExecutorProxy] ️ Job execution time: %d ms%n",
                (executionEnd - executionStart));
    }

    private void releaseConnection(Connection connection) {
        System.out.println("[JobExecutorProxy]  Releasing database connection...");

        connectionManager.release(connection);

        System.out.printf("[JobExecutorProxy] Connection released: %s (Available: %d)%n",
                connection.getId(), connectionManager.availableConnections());
    }

    private void logJobSuccess(Job job, long startTime) {
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        System.out.println("\n" + "=".repeat(60));
        System.out.println("[JobExecutorProxy]  JOB EXECUTION COMPLETED");
        System.out.println("[JobExecutorProxy] Job: " + job.getName());
        System.out.println("[JobExecutorProxy] Status: SUCCESS");
        System.out.println("[JobExecutorProxy] Total execution time: " + totalTime + " ms");
        System.out.println("=".repeat(60));
    }

    private void handleJobFailure(Job job, Exception error, long startTime) {
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        System.err.println("\n" + "=".repeat(60));
        System.err.println("[JobExecutorProxy] JOB EXECUTION FAILED");
        System.err.println("[JobExecutorProxy] Job: " + job.getName());
        System.err.println("[JobExecutorProxy] Error: " + error.getMessage());
        System.err.println("[JobExecutorProxy] Total time before failure: " + totalTime + " ms");
        System.err.println("[JobExecutorProxy] Stack trace:");
        error.printStackTrace();
        System.err.println("=".repeat(60));
    }

    public void executeDirect(Job job, Connection connection) {
        System.out.println("[JobExecutorProxy] ⚡ Direct execution (bypassing proxy controls)");

        JobStrategy strategy = strategyFactory.getStrategy(job.getType());
        executor.executeJob(job, strategy, connection);
    }
}