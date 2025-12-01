package edu.najah.cap.advance.assignments.assignment1.Security;

import edu.najah.cap.advance.assignments.assignment1.model.UserType;
import edu.najah.cap.advance.assignments.assignment1.job.JobType;

public interface PermissionProvider {

    boolean hasPermission(UserType userType, JobType jobType);

    default boolean canView(UserType userType, JobType jobType) {
        return hasPermission(userType, jobType);
    }

    default boolean canCreate(UserType userType, JobType jobType) {
        return hasPermission(userType, jobType);
    }

    default boolean canDelete(UserType userType, JobType jobType) {
        return userType == UserType.ADMIN;
    }

    default String getPermissionDescription(UserType userType, JobType jobType) {
        boolean hasPerm = hasPermission(userType, jobType);
        return String.format("User type '%s' %s execute '%s' jobs",
                userType, hasPerm ? "can" : "cannot", jobType);
    }

    default void validatePermissionParameters(UserType userType, JobType jobType) {
        if (userType == null) {
            throw new IllegalArgumentException("UserType cannot be null");
        }
        if (jobType == null) {
            throw new IllegalArgumentException("JobType cannot be null");
        }
    }
}