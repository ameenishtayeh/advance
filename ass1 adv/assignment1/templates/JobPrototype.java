package edu.najah.cap.advance.assignments.assignment1.templates;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;

public interface JobPrototype extends Cloneable {

    JobPrototype clone();

    JobType getType();
    String getName();
    String getConfig();
    String getTemplateBody();

    default boolean validate() {
        return getType() != null &&
                getName() != null && !getName().trim().isEmpty() &&
                getConfig() != null &&
                getTemplateBody() != null;
    }

    default String getTemplateInfo() {
        return String.format("Template[Type=%s, Name=%s, ConfigLength=%d, BodyLength=%d]",
                getType(), getName(),
                getConfig().length(), getTemplateBody().length());
    }

    default JobPrototype customize(String newName, String newConfig) {
        JobPrototype clone = this.clone();
        return clone;
    }
}