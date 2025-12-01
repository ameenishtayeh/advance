package edu.najah.cap.advance.assignments.assignment1.executor;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;
import java.util.HashMap;
import java.util.Map;

public class JobStrategyFactory {

    private final Map<JobType, JobStrategy> strategyMap;

    public JobStrategyFactory() {
        strategyMap = new HashMap<>();
        registerDefaultStrategies();
    }

    private void registerDefaultStrategies() {
        strategyMap.put(JobType.EMAIL, new EmailJobStrategy());
        strategyMap.put(JobType.DATA, new DataJobStrategy());
        strategyMap.put(JobType.REPORT, new ReportJobStrategy());

        System.out.println("[JobStrategyFactory] Default strategies registered");
    }

    public JobStrategy getStrategy(JobType jobType) {
        if (jobType == null) {
            throw new IllegalArgumentException("JobType cannot be null");
        }

        JobStrategy strategy = strategyMap.get(jobType);
        if (strategy == null) {
            throw new IllegalArgumentException(
                    String.format("No strategy registered for job type: %s", jobType)
            );
        }
        return strategy;
    }

    public void registerStrategy(JobType jobType, JobStrategy strategy) {
        if (jobType == null) {
            throw new IllegalArgumentException("JobType cannot be null");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        strategyMap.put(jobType, strategy);
        System.out.printf("[JobStrategyFactory] Registered %s for job type: %s%n",
                strategy.getClass().getSimpleName(), jobType);
    }

    public boolean hasStrategy(JobType jobType) {
        return strategyMap.containsKey(jobType);
    }

    public JobType[] getRegisteredJobTypes() {
        return strategyMap.keySet().toArray(new JobType[0]);
    }

    public void clearStrategies() {
        strategyMap.clear();
        System.out.println("[JobStrategyFactory] All strategies cleared");
    }
}