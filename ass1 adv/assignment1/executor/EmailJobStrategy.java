package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.connections.Connection;
import edu.najah.cap.advance.assignments.assignment1.job.Job;

public class EmailJobStrategy implements JobStrategy {

    @Override
    public void executeJob(Job job, Connection connection) throws Exception {
        validateInputs(job, connection);

        System.out.println("[EmailJobStrategy] Preparing to send email...");
        System.out.println("[EmailJobStrategy] Job config: " + job.getConfig());
        System.out.println("[EmailJobStrategy] Recipient info extracted from config");

        String emailContent = buildEmailContent(job);
        System.out.println("[EmailJobStrategy] Email content: " + emailContent);

        String query = String.format(
                "INSERT INTO email_log (job_id, email_to, email_subject, status) " +
                        "VALUES ('%s', 'recipient@example.com', 'Job Notification', 'SENT')",
                job.getId()
        );
        connection.executeQuery(query);

        System.out.println("[EmailJobStrategy]  Email sent successfully for job: " + job.getName());
    }

    private void validateInputs(Job job, Connection connection) {
        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
        if (job.getConfig() == null || job.getConfig().trim().isEmpty()) {
            throw new IllegalArgumentException("Email job requires configuration");
        }
    }

    private String buildEmailContent(Job job) {
        return String.format(
                "Notification for job '%s' (ID: %s). Config: %s",
                job.getName(), job.getId(), job.getConfig()
        );
    }
}