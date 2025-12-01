package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.connections.Connection;
import edu.najah.cap.advance.assignments.assignment1.job.Job;

public class ReportJobStrategy implements JobStrategy {

    @Override
    public void executeJob(Job job, Connection connection) throws Exception {
        validateInputs(job, connection);

        System.out.println("[ReportJobStrategy] Starting report generation...");
        System.out.println("[ReportJobStrategy] Report config: " + job.getConfig());

        System.out.println("[ReportJobStrategy]  Gathering report data");
        String dataQuery = String.format(
                "SELECT * FROM report_data WHERE report_name = '%s' AND period = 'CURRENT'",
                job.getName()
        );
        connection.executeQuery(dataQuery);

        System.out.println("[ReportJobStrategy]  Generating report document");
        String reportPath = generateReportPath(job);

        String metadataQuery = String.format(
                "INSERT INTO generated_reports (job_id, report_name, report_path, " +
                        "generated_at, format) VALUES ('%s', '%s', '%s', CURRENT_TIMESTAMP, 'PDF')",
                job.getId(), job.getName(), reportPath
        );
        connection.executeQuery(metadataQuery);

        String statusQuery = String.format(
                "UPDATE report_queue SET status = 'COMPLETED', " +
                        "completed_at = CURRENT_TIMESTAMP WHERE job_id = '%s'",
                job.getId()
        );
        connection.executeQuery(statusQuery);

        System.out.println("[ReportJobStrategy]  Report generated successfully: " + job.getName());
        System.out.println("[ReportJobStrategy]  Report saved at: " + reportPath);
    }

    private void validateInputs(Job job, Connection connection) {
        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
        if (job.getName() == null || job.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Report job requires a name");
        }
    }

    private String generateReportPath(Job job) {
        return String.format("/reports/%s/%s_report_%s.pdf",
                getReportCategory(job),
                job.getName().toLowerCase().replace(" ", "_"),
                System.currentTimeMillis()
        );
    }

    private String getReportCategory(Job job) {
        if (job.getName().toLowerCase().contains("monthly")) {
            return "monthly";
        } else if (job.getName().toLowerCase().contains("weekly")) {
            return "weekly";
        } else if (job.getName().toLowerCase().contains("daily")) {
            return "daily";
        }
        return "general";
    }
}