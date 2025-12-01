package edu.najah.cap.advance.assignments.assignment1.templates;

import edu.najah.cap.advance.assignments.assignment1.job.JobType;

public class EmailJobTemplate extends AbstractJobTemplate {

    private String subjectTemplate;
    private String recipientTemplate;
    private String signature;

    public EmailJobTemplate(String name, String config, String templateBody) {
        super(JobType.EMAIL, name, config, templateBody);
        initializeEmailFields();
    }

    public EmailJobTemplate(String name, String config, String templateBody,
                            String subjectTemplate, String recipientTemplate, String signature) {
        super(JobType.EMAIL, name, config, templateBody);
        this.subjectTemplate = subjectTemplate;
        this.recipientTemplate = recipientTemplate;
        this.signature = signature;
    }

    private void initializeEmailFields() {
        this.subjectTemplate = extractFromConfig("subject", "Notification");
        this.recipientTemplate = extractFromConfig("recipient", "user@example.com");
        this.signature = extractFromConfig("signature", "Best regards,\nThe System");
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
        EmailJobTemplate clone = (EmailJobTemplate) super.clone();
        System.out.printf("[EmailJobTemplate] Cloned email template: %s%n", getName());
        return clone;
    }

    public String getSubjectTemplate() {
        return subjectTemplate;
    }

    public String getRecipientTemplate() {
        return recipientTemplate;
    }

    public String getSignature() {
        return signature;
    }

    public void setSubjectTemplate(String subjectTemplate) {
        this.subjectTemplate = subjectTemplate;
        System.out.printf("[EmailJobTemplate] Updated subject for template: %s%n", getName());
    }

    public void setRecipientTemplate(String recipientTemplate) {
        this.recipientTemplate = recipientTemplate;
        System.out.printf("[EmailJobTemplate] Updated recipient for template: %s%n", getName());
    }

    public void setSignature(String signature) {
        this.signature = signature;
        System.out.printf("[EmailJobTemplate] Updated signature for template: %s%n", getName());
    }

    public String generateEmail(String jobName) {
        return String.format(
                "Subject: %s\n\n%s\n\n%s\n\n%s",
                subjectTemplate.replace("{job}", jobName),
                templateBody.replace("{job}", jobName),
                signature,
                "Generated from template: " + getName()
        );
    }

    @Override
    public String toString() {
        return String.format(
                "EmailJobTemplate[ID=%s, Name=%s, Subject=%s, Recipient=%s]",
                getTemplateId(), getName(), subjectTemplate, recipientTemplate
        );
    }
}