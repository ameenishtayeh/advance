package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.connections.Connection;
import edu.najah.cap.advance.assignments.assignment1.job.Job;


public class DataJobStrategy implements JobStrategy {

    @Override
    public void executeJob(Job job, Connection connection) throws Exception {
        validateInputs(job, connection);

        System.out.println("[DataJobStrategy] Starting data processing job...");
        System.out.println("[DataJobStrategy] Processing config: " + job.getConfig());

        System.out.println("[DataJobStrategy] Extracting data from source");
        String extractQuery = String.format(
                "SELECT * FROM data_source WHERE job_id = '%s' AND status = 'PENDING'",
                job.getId()
        );
        connection.executeQuery(extractQuery);

        System.out.println("[DataJobStrategy] Transforming data");
        simulateDataTransformation();

        System.out.println("[DataJobStrategy]  Loading processed data");
        String loadQuery = String.format(
                "INSERT INTO processed_results (job_id, processed_at, rows_processed) " +
                        "VALUES ('%s', CURRENT_TIMESTAMP, %d)",
                job.getId(), estimateProcessedRows(job)
        );
        connection.executeQuery(loadQuery);

        String updateQuery = String.format(
                "UPDATE data_source SET status = 'PROCESSED' WHERE job_id = '%s'",
                job.getId()
        );
        connection.executeQuery(updateQuery);

        System.out.println("[DataJobStrategy]  Data processing completed for job: " + job.getName());
    }

    private void validateInputs(Job job, Connection connection) {
        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
    }

    private void simulateDataTransformation() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[DataJobStrategy] Data transformation interrupted");
        }
    }

    private int estimateProcessedRows(Job job) {
        return Math.abs(job.getName().hashCode() % 1000) + 1;
    }
}