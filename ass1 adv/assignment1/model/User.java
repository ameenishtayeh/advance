package edu.najah.cap.advance.assignments.assignment1.model;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class User {

    private final String id;
    private final String username;
    private final UserType type;
    private final LocalDateTime createdAt;
    private final List<String> activityLog;
    private String email;
    private boolean isActive;

    public User(String username, UserType type) {
        this(username, type, null);
    }

    public User(String username, UserType type, String email) {
        validateUserParameters(username, type);

        this.id = generateUserId(username);
        this.username = username;
        this.type = type;
        this.email = email;
        this.createdAt = LocalDateTime.now();
        this.activityLog = new ArrayList<>();
        this.isActive = true;

        logActivity("User created");
        System.out.printf("[User] Created user: %s (Type: %s)%n", username, type);
    }

    private void validateUserParameters(String username, UserType type) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (username.length() < 3 || username.length() > 50) {
            throw new IllegalArgumentException("Username must be between 3 and 50 characters");
        }
        if (type == null) {
            throw new IllegalArgumentException("User type cannot be null");
        }
    }

    private String generateUserId(String username) {
        String prefix = "USER";
        String nameHash = String.valueOf(Math.abs(username.hashCode()) % 10000);
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);

        return String.format("%s-%s-%s", prefix, nameHash, uniquePart);
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return username;
    }

    public UserType getType() {
        return type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActive() {
        return isActive;
    }

    public List<String> getActivityLog() {
        return Collections.unmodifiableList(activityLog);
    }

    public void setEmail(String email) {
        this.email = email;
        logActivity("Email updated to: " + (email != null ? email : "none"));
    }

    public void setActive(boolean active) {
        boolean oldStatus = this.isActive;
        this.isActive = active;

        if (oldStatus != active) {
            String action = active ? "activated" : "deactivated";
            logActivity("Account " + action);
            System.out.printf("[User] %s account %s%n", username, action);
        }
    }

    public void logActivity(String activity) {
        if (activity == null || activity.trim().isEmpty()) {
            return;
        }

        String timestamp = LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );
        String logEntry = String.format("[%s] %s", timestamp, activity);
        activityLog.add(logEntry);

        if (activityLog.size() > 100) {
            activityLog.remove(0);
        }
    }

    public boolean canExecuteJobType(JobType jobType) {
        if (jobType == null) {
            return false;
        }

        logActivity("Checked permission for job type: " + jobType);

        if (type == UserType.ADMIN) {
            return true;
        }

        if (type == UserType.NORMAL) {
            return jobType == JobType.EMAIL || jobType == JobType.DATA;
        }

        if (type == UserType.VIEWER) {
            return jobType == JobType.REPORT;
        }

        return false;
    }

    public boolean canViewReports() {
        return type.canViewReports();
    }

    public boolean canCreateJobs() {
        return type.canCreateJobs();
    }

    public boolean isAdmin() {
        return type.isAdmin();
    }

    public String getSummary() {
        return String.format(
                "User[ID=%s, Username=%s, Type=%s, Active=%s, Created=%s, Email=%s]",
                id, username, type, isActive,
                createdAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                email != null ? email : "Not set"
        );
    }

    public List<String> getRecentActivities(int count) {
        if (count <= 0) {
            return Collections.emptyList();
        }

        int start = Math.max(0, activityLog.size() - count);
        return new ArrayList<>(activityLog.subList(start, activityLog.size()));
    }

    public void clearActivityLog() {
        int clearedCount = activityLog.size();
        activityLog.clear();
        logActivity("Activity log cleared (removed " + clearedCount + " entries)");
    }

    @Override
    public String toString() {
        return getSummary();
    }

    public static User createDemoUser(UserType type) {
        String demoName = "demo_" + type.name().toLowerCase() + "_" +
                (System.currentTimeMillis() % 1000);
        String demoEmail = demoName + "@example.com";

        return new User(demoName, type, demoEmail);
    }
}