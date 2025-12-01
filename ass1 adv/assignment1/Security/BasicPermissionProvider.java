package edu.najah.cap.advance.assignments.assignment1.Security;

import edu.najah.cap.advance.assignments.assignment1.model.UserType;
import edu.najah.cap.advance.assignments.assignment1.job.JobType;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BasicPermissionProvider implements PermissionProvider {

    private final Map<UserType, Set<JobType>> permissionMap;

    public BasicPermissionProvider() {
        permissionMap = new EnumMap<>(UserType.class);
        setupDefaultPermissions();
        System.out.println("[BasicPermissionProvider] Initialized with default permissions");
    }

    public BasicPermissionProvider(Map<UserType, Set<JobType>> customPermissions) {
        if (customPermissions == null) {
            throw new IllegalArgumentException("Custom permissions cannot be null");
        }

        permissionMap = new EnumMap<>(customPermissions);
        System.out.println("[BasicPermissionProvider] Initialized with custom permissions");
    }

    private void setupDefaultPermissions() {
        Set<JobType> adminPermissions = new HashSet<>();
        adminPermissions.add(JobType.EMAIL);
        adminPermissions.add(JobType.DATA);
        adminPermissions.add(JobType.REPORT);
        permissionMap.put(UserType.ADMIN, adminPermissions);

        Set<JobType> normalPermissions = new HashSet<>();
        normalPermissions.add(JobType.EMAIL);
        normalPermissions.add(JobType.DATA);
        permissionMap.put(UserType.NORMAL, normalPermissions);

        Set<JobType> viewerPermissions = new HashSet<>();
        viewerPermissions.add(JobType.REPORT);
        permissionMap.put(UserType.VIEWER, viewerPermissions);
    }

    @Override
    public boolean hasPermission(UserType userType, JobType jobType) {
        validatePermissionParameters(userType, jobType);

        Set<JobType> allowedJobs = permissionMap.get(userType);
        if (allowedJobs == null) {
            System.err.printf("[BasicPermissionProvider] No permissions configured for user type: %s%n", userType);
            return false;
        }

        boolean hasPermission = allowedJobs.contains(jobType);

        logPermissionCheck(userType, jobType, hasPermission);

        return hasPermission;
    }

    @Override
    public boolean canView(UserType userType, JobType jobType) {
        if (userType == UserType.VIEWER && jobType == JobType.REPORT) {
            return true;
        }
        return hasPermission(userType, jobType);
    }

    @Override
    public boolean canDelete(UserType userType, JobType jobType) {
        return userType == UserType.ADMIN && hasPermission(userType, jobType);
    }

    private void logPermissionCheck(UserType userType, JobType jobType, boolean granted) {
        String status = granted ? " GRANTED" : " DENIED";
        System.out.printf("[BasicPermissionProvider] Permission check: %s -> %s = %s%n",
                userType, jobType, status);
    }

    public boolean addPermission(UserType userType, JobType jobType) {
        validatePermissionParameters(userType, jobType);

        Set<JobType> permissions = permissionMap.get(userType);
        if (permissions == null) {
            permissions = new HashSet<>();
            permissionMap.put(userType, permissions);
        }

        boolean added = permissions.add(jobType);
        if (added) {
            System.out.printf("[BasicPermissionProvider] Added permission: %s can execute %s jobs%n",
                    userType, jobType);
        }
        return added;
    }

    public boolean removePermission(UserType userType, JobType jobType) {
        validatePermissionParameters(userType, jobType);

        Set<JobType> permissions = permissionMap.get(userType);
        if (permissions == null) {
            return false;
        }

        boolean removed = permissions.remove(jobType);
        if (removed) {
            System.out.printf("[BasicPermissionProvider] Removed permission: %s cannot execute %s jobs%n",
                    userType, jobType);
        }
        return removed;
    }

    public Set<JobType> getPermissions(UserType userType) {
        if (userType == null) {
            throw new IllegalArgumentException("UserType cannot be null");
        }

        Set<JobType> permissions = permissionMap.get(userType);
        if (permissions == null) {
            return new HashSet<>();
        }
        return new HashSet<>(permissions);
    }

    public boolean hasAnyPermission(UserType userType) {
        Set<JobType> permissions = getPermissions(userType);
        return !permissions.isEmpty();
    }

    public void resetToDefaults() {
        permissionMap.clear();
        setupDefaultPermissions();
        System.out.println("[BasicPermissionProvider] Reset to default permissions");
    }

    public String getPermissionSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Permission Summary:\n");

        for (UserType userType : UserType.values()) {
            Set<JobType> permissions = getPermissions(userType);
            sb.append(String.format("  %s: ", userType));

            if (permissions.isEmpty()) {
                sb.append("No permissions");
            } else {
                sb.append(permissions.toString());
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    public void testAllPermissions() {
        System.out.println("\n[BasicPermissionProvider] Testing all permission combinations:");
        System.out.println("=".repeat(60));

        for (UserType userType : UserType.values()) {
            for (JobType jobType : JobType.values()) {
                boolean canExecute = hasPermission(userType, jobType);
                System.out.printf("%-10s -> %-20s : %s%n",
                        userType, jobType,
                        canExecute ? "ALLOWED" : "DENIED");
            }
        }

        System.out.println("=".repeat(60));
    }
}