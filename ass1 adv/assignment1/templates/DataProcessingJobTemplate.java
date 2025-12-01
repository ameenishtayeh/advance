package edu.najah.cap.advance.assignments.assignment1.templates;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;

public class DataProcessingJobTemplate extends AbstractJobTemplate {

    private String sourceFormat;
    private String targetFormat;
    private String transformationRules;
    private int batchSize;

    public DataProcessingJobTemplate(String name, String config, String templateBody) {
        super(JobType.DATA, name, config, templateBody);
        initializeDataFields();
    }

    public DataProcessingJobTemplate(String name, String config, String templateBody,
                                     String sourceFormat, String targetFormat,
                                     String transformationRules, int batchSize) {
        super(JobType.DATA, name, config, templateBody);
        this.sourceFormat = sourceFormat;
        this.targetFormat = targetFormat;
        this.transformationRules = transformationRules;
        this.batchSize = batchSize;
    }

    private void initializeDataFields() {
        this.sourceFormat = extractFromConfig("source_format", "CSV");
        this.targetFormat = extractFromConfig("target_format", "JSON");
        this.transformationRules = extractFromConfig("transform", "none");
        this.batchSize = Integer.parseInt(extractFromConfig("batch_size", "1000"));
    }

    private String extractFromConfig(String key, String defaultValue) {
        if (config.contains(key + "=")) {
            String[] parts = config.split(";");
            for (String part : parts) {
                if (part.trim().startsWith(key + "=")) {
                    return part.split("=", 2)[1].trim();
                }
            }
        }
        return defaultValue;
    }

    @Override
    public JobPrototype clone() {
        DataProcessingJobTemplate clone = (DataProcessingJobTemplate) super.clone();

        System.out.printf("[DataProcessingJobTemplate] Cloned data template: %s%n", getName());
        return clone;
    }

    public String getSourceFormat() {
        return sourceFormat;
    }

    public String getTargetFormat() {
        return targetFormat;
    }

    public String getTransformationRules() {
        return transformationRules;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setSourceFormat(String sourceFormat) {
        this.sourceFormat = sourceFormat;
        System.out.printf("[DataProcessingJobTemplate] Updated source format for template: %s%n", getName());
    }

    public void setTargetFormat(String targetFormat) {
        this.targetFormat = targetFormat;
        System.out.printf("[DataProcessingJobTemplate] Updated target format for template: %s%n", getName());
    }

    public void setTransformationRules(String transformationRules) {
        this.transformationRules = transformationRules;
        System.out.printf("[DataProcessingJobTemplate] Updated transformation rules for template: %s%n", getName());
    }

    public void setBatchSize(int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive");
        }
        this.batchSize = batchSize;
        System.out.printf("[DataProcessingJobTemplate] Updated batch size for template: %s%n", getName());
    }

    public boolean validateForProcessing() {
        if (sourceFormat == null || sourceFormat.trim().isEmpty()) {
            return false;
        }
        if (targetFormat == null || targetFormat.trim().isEmpty()) {
            return false;
        }
        if (batchSize <= 0) {
            return false;
        }
        return true;
    }

    public String getProcessingInstructions() {
        return String.format(
                "Process data from %s to %s format\n" +
                        "Transformation rules: %s\n" +
                        "Batch size: %d records\n" +
                        "Template: %s",
                sourceFormat, targetFormat, transformationRules, batchSize, getName()
        );
    }

    @Override
    public String toString() {
        return String.format(
                "DataProcessingJobTemplate[ID=%s, Name=%s, Source=%s, Target=%s, Batch=%d]",
                getTemplateId(), getName(), sourceFormat, targetFormat, batchSize
        );
    }
}