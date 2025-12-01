package edu.najah.cap.advance.assignments.assignment1.job;

import edu.najah.cap.advance.assignments.assignment1.templates.JobPrototype;
import java.util.UUID;

public class JobFactory implements JobCreator {

    @Override
    public Job createJob(JobType jobType, String jobName, String config) {
        validateCreationParameters(jobType, jobName, config);

        String jobId = generateJobId(jobType);
        Job job = new Job(jobId, jobType, jobName, config);

        System.out.printf("[JobFactory] Created job: %s (ID: %s, Type: %s)%n",
                jobName, jobId, jobType);

        return job;
    }

    public Job createJobFromPrototype(JobPrototype prototype, String customConfig) {
        if (prototype == null) {
            throw new IllegalArgumentException("Prototype cannot be null");
        }

        JobPrototype cloned = prototype.clone();
        String config = customConfig != null ? customConfig : cloned.getConfig();

        Job job = createJob(cloned.getType(), cloned.getName(), config);

        System.out.printf("[JobFactory] Created job from prototype: %s (Type: %s)%n",
                cloned.getName(), cloned.getType());

        return job;
    }

    public Job createJobFromPrototype(JobPrototype prototype) {
        return createJobFromPrototype(prototype, null);
    }

    public Job[] createJobBatch(JobType jobType, String baseName, String config, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }

        Job[] jobs = new Job[count];
        for (int i = 0; i < count; i++) {
            String jobName = String.format("%s-%03d", baseName, i + 1);
            jobs[i] = createJob(jobType, jobName, config);
        }

        System.out.printf("[JobFactory] Created batch of %d %s jobs%n", count, jobType);
        return jobs;
    }

    private void validateCreationParameters(JobType jobType, String jobName, String config) {
        if (!canCreateJob(jobType, jobName, config)) {
            throw new IllegalArgumentException(
                    String.format("Cannot create job. Type: %s, Name: %s, Config: %s",
                            jobType, jobName, config)
            );
        }
    }

    private String generateJobId(JobType jobType) {
        String prefix = "JOB";
        String typeCode = jobType.name().substring(0, Math.min(3, jobType.name().length()));
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        String timestamp = String.valueOf(System.currentTimeMillis() % 1000000);

        return String.format("%s-%s-%s-%s", prefix, typeCode, uniquePart, timestamp);
    }

    public Job createJobWithAutoName(JobType jobType, String config) {
        String autoName = String.format("%s-Job-%d",
                jobType.getDescription(),
                System.currentTimeMillis() % 1000);
        return createJob(jobType, autoName, config);
    }

    public boolean testJobCreation(JobType jobType, String jobName, String config) {
        try {
            Job testJob = createJob(jobType, jobName, config);
            boolean configValid = testJob.validateConfig();
            System.out.printf("[JobFactory] Test creation: %s - Config valid: %s%n",
                    testJob.getName(), configValid);
            return configValid;
        } catch (Exception e) {
            System.out.printf("[JobFactory] Test creation failed: %s%n", e.getMessage());
            return false;
        }
    }
}