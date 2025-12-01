package edu.najah.cap.advance.assignments.assignment1.job;

import edu.najah.cap.advance.assignments.assignment1.model.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Job {

    private final String id;
    private final JobType type;
    private final String name;
    private final String config;
    private final LocalDateTime createdAt;
    private User requestedBy;
    private JobStatus status;
    private String errorMessage;

    public Job(String id, JobType type, String name, String config) {
        validateConstructorParams(id, type, name);

        this.id = id;
        this.type = type;
        this.name = name;
        this.config = config != null ? config : "";
        this.createdAt = LocalDateTime.now();
        this.status = JobStatus.CREATED;

        System.out.printf("[Job] Created job: %s (ID: %s, Type: %s)%n",
                name, id, type);
    }

    public Job(JobType type, String name, String config) {
        this(generateJobId(type, name), type, name, config);
    }

    private void validateConstructorParams(String id, JobType type, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Job ID cannot be null or empty");
        }
        if (type == null) {
            throw new IllegalArgumentException("Job type cannot be null");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Job name cannot be null or empty");
        }
    }

    private static String generateJobId(JobType type, String name) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String nameHash = String.valueOf(Math.abs(name.hashCode()) % 10000);
        return String.format("JOB-%s-%s-%s-%s",
                type.name().charAt(0),
                timestamp,
                nameHash,
                System.currentTimeMillis() % 1000);
    }

    public String getId() {
        return id;
    }

    public JobType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getConfig() {
        return config;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public JobStatus getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setRequestedBy(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.requestedBy = user;
        System.out.printf("[Job] %s assigned to user: %s%n", name, user.getName());
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public void setStatus(JobStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        JobStatus oldStatus = this.status;
        this.status = status;

        System.out.printf("[Job] %s status changed: %s -> %s%n",
                name, oldStatus, status);
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        if (errorMessage != null && !errorMessage.trim().isEmpty()) {
            System.out.printf("[Job] %s error: %s%n", name, errorMessage);
        }
    }

    public boolean validateConfig() {
        if (config == null || config.trim().isEmpty()) {
            setErrorMessage("Job configuration is empty");
            return false;
        }

        switch (type) {
            case EMAIL:
                return validateEmailConfig();
            case DATA:
                return validateDataConfig();
            case REPORT:
                return validateReportConfig();
            default:
                return true;
        }
    }

    private boolean validateEmailConfig() {
        if (!config.contains("recipient=") && !config.contains("to=")) {
            setErrorMessage("Email job requires recipient configuration");
            return false;
        }
        return true;
    }

    private boolean validateDataConfig() {
        if (!config.contains("source=") || !config.contains("target=")) {
            setErrorMessage("Data job requires source and target configuration");
            return false;
        }
        return true;
    }

    private boolean validateReportConfig() {
        if (!config.contains("format=")) {
            setErrorMessage("Report job requires format configuration");
            return false;
        }
        return true;
    }

    public String getSummary() {
        return String.format(
                "Job[ID=%s, Name=%s, Type=%s, Status=%s, Created=%s, RequestedBy=%s]",
                id, name, type, status,
                createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                requestedBy != null ? requestedBy.getName() : "None"
        );
    }

    @Override
    public String toString() {
        return getSummary();
    }

    public enum JobStatus {
        CREATED,
        PENDING,
        RUNNING,
        COMPLETED,
        FAILED,
        CANCELLED
    }
}