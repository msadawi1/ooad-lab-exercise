package model.enums;

public enum SessionType {
    ORAL_SESSION("Oral Session"),
    POSTER_SESSION("Poster Session");

    private final String displayName;

    SessionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
