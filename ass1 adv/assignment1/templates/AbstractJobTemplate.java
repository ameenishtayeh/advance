package edu.najah.cap.advance.assignments.assignment1.templates;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;

public abstract class AbstractJobTemplate implements JobPrototype {

    protected JobType type;
    protected String name;
    protected String config;
    protected String templateBody;
    protected final String templateId;
    protected long creationTime;

    protected AbstractJobTemplate(JobType type, String name, String config, String templateBody) {
        validateTemplateParameters(type, name, config, templateBody);

        this.type = type;
        this.name = name;
        this.config = config;
        this.templateBody = templateBody;
        this.templateId = generateTemplateId(type, name);
        this.creationTime = System.currentTimeMillis();

        System.out.printf("[AbstractJobTemplate] Created template: %s (Type: %s)%n",
                name, type);
    }

    private void validateTemplateParameters(JobType type, String name,
                                            String config, String templateBody) {
        if (type == null) {
            throw new IllegalArgumentException("JobType cannot be null");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        if (config == null) {
            throw new IllegalArgumentException("Template config cannot be null");
        }
        if (templateBody == null) {
            throw new IllegalArgumentException("Template body cannot be null");
        }
    }

    private String generateTemplateId(JobType type, String name) {
        String timestamp = String.valueOf(System.currentTimeMillis() % 1000000);
        String nameHash = String.valueOf(Math.abs(name.hashCode()) % 10000);
        return String.format("TMP-%s-%s-%s",
                type.name().substring(0, Math.min(3, type.name().length())),
                nameHash, timestamp);
    }

    @Override
    public JobType getType() {
        return type;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getConfig() {
        return config;
    }

    @Override
    public String getTemplateBody() {
        return templateBody;
    }

    public String getTemplateId() {
        return templateId;
    }

    public long getCreationTime() {
        return creationTime;
    }

    @Override
    public JobPrototype clone() {
        try {
            AbstractJobTemplate clone = (AbstractJobTemplate) super.clone();
            System.out.printf("[AbstractJobTemplate] Cloned template: %s%n", name);
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Cloning failed for template: " + name, e);
        }
    }

    @Override
    public JobPrototype customize(String newName, String newConfig) {
        AbstractJobTemplate clone = (AbstractJobTemplate) this.clone();
        if (newName != null && !newName.trim().isEmpty()) {
            clone.name = newName;
        }
        if (newConfig != null) {
            clone.config = newConfig;
        }
        System.out.printf("[AbstractJobTemplate] Customized template: %s -> %s%n",
                this.name, clone.name);
        return clone;
    }

    public void updateConfig(String newConfig) {
        if (newConfig == null) {
            throw new IllegalArgumentException("New config cannot be null");
        }
        this.config = newConfig;
        System.out.printf("[AbstractJobTemplate] Updated config for template: %s%n", name);
    }

    public void updateTemplateBody(String newBody) {
        if (newBody == null) {
            throw new IllegalArgumentException("New template body cannot be null");
        }
        this.templateBody = newBody;
        System.out.printf("[AbstractJobTemplate] Updated body for template: %s%n", name);
    }

    public int getEstimatedSize() {
        int size = 0;
        if (name != null) size += name.length() * 2;
        if (config != null) size += config.length() * 2;
        if (templateBody != null) size += templateBody.length() * 2;
        return size;
    }

    @Override
    public String toString() {
        return String.format(
                "AbstractJobTemplate[ID=%s, Type=%s, Name=%s, Size=%d bytes, Created=%d]",
                templateId, type, name, getEstimatedSize(), creationTime
        );
    }
}