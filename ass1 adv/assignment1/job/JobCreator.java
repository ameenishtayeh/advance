package edu.najah.cap.advance.assignments.assignment1.job;

public interface JobCreator {

    Job createJob(JobType jobType, String jobName, String config);

    default Job createJob(JobType jobType, String jobName) {
        return createJob(jobType, jobName, getDefaultConfig(jobType));
    }

    default String getDefaultConfig(JobType jobType) {
        if (jobType == null) {
            throw new IllegalArgumentException("JobType cannot be null");
        }

        switch (jobType) {
            case EMAIL:
                return "format=HTML;priority=normal;recipient=user@example.com";
            case DATA:
                return "source=database;target=warehouse;batch_size=1000";
            case REPORT:
                return "format=PDF;pagesize=A4;include_charts=true";
            default:
                return "";
        }
    }
    default boolean canCreateJob(JobType jobType, String jobName, String config) {
        return jobType != null &&
                jobName != null && !jobName.trim().isEmpty() &&
                config != null;
    }
}