package edu.najah.cap.advance.assignments.assignment1.job;

public enum JobType {

    EMAIL("Email Job"),

    DATA("Data Processing Job"),

    REPORT("Report Generation Job");

    private final String description;

    JobType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static JobType fromString(String typeString) {
        if (typeString == null || typeString.trim().isEmpty()) {
            throw new IllegalArgumentException("Job type string cannot be null or empty");
        }

        try {
            return JobType.valueOf(typeString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    String.format("Invalid job type: '%s'. Valid types are: %s",
                            typeString, getValidTypes())
            );
        }
    }

    public static String getValidTypes() {
        JobType[] types = JobType.values();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < types.length; i++) {
            sb.append(types[i].name());
            if (i < types.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public boolean requiresDatabase() {
        return this != EMAIL;
    }

    public boolean canBeScheduled() {
        return true;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", name(), description);
    }
}