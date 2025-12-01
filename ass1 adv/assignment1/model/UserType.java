package edu.najah.cap.advance.assignments.assignment1.model;

public enum UserType {

    ADMIN("Administrator", 100),

    NORMAL("Normal User", 50),

    VIEWER("Viewer", 10);

    private final String displayName;
    private final int permissionLevel;

    UserType(String displayName, int permissionLevel) {
        this.displayName = displayName;
        this.permissionLevel = permissionLevel;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPermissionLevel() {
        return permissionLevel;
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }

    public boolean canExecuteJobs() {
        return this != VIEWER;
    }

    public boolean canViewReports() {
        return true;
    }

    public boolean canCreateJobs() {
        return this != VIEWER;
    }

    public static UserType fromString(String typeString) {
        if (typeString == null || typeString.trim().isEmpty()) {
            throw new IllegalArgumentException("User type string cannot be null or empty");
        }

        try {
            return UserType.valueOf(typeString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    String.format("Invalid user type: '%s'. Valid types are: %s",
                            typeString, getValidTypes())
            );
        }
    }

    public static String getValidTypes() {
        UserType[] types = UserType.values();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < types.length; i++) {
            sb.append(types[i].name());
            if (i < types.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public boolean hasPermissionLevelAtLeast(UserType other) {
        return this.permissionLevel >= other.permissionLevel;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", name(), displayName);
    }
}