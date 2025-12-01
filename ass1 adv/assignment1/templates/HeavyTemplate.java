package edu.najah.cap.advance.assignments.assignment1.templates;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;


@Deprecated
public class HeavyTemplate {

    private final JobType type;
    private final String name;
    private final String config;
    private final String templateBody;

    public HeavyTemplate(JobType type, String name, String config, String templateBody) {
        this.type = type;
        this.name = name;
        this.config = config;
        this.templateBody = templateBody;

        System.out.printf("[HeavyTemplate] Created legacy template: %s (Type: %s)%n",
                name, type);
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

    public String getTemplateBody() {
        return templateBody;
    }

    public JobPrototype toJobPrototype() {
        System.out.printf("[HeavyTemplate] Converting to JobPrototype: %s%n", name);

        switch (type) {
            case EMAIL:
                return new EmailJobTemplate(name, config, templateBody);
            case DATA:
                return new DataProcessingJobTemplate(name, config, templateBody);
            case REPORT:
                return new ReportJobTemplate(name, config, templateBody);
            default:
                throw new IllegalArgumentException("Unsupported job type: " + type);
        }
    }

    public edu.najah.cap.advance.assignments.assignment1.job.Job createJobInstance() {
        String jobId = String.format("%s_%s_%d",
                templateBody.hashCode(),
                type.name(),
                System.currentTimeMillis());

        return new edu.najah.cap.advance.assignments.assignment1.job.Job(
                jobId, type, name, config
        );
    }

    @Override
    public String toString() {
        return String.format(
                "HeavyTemplate[Type=%s, Name=%s, ConfigLength=%d, BodyLength=%d]",
                type, name, config.length(), templateBody.length()
        );
    }
}