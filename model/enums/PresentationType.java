package model.enums;

public enum PresentationType {
    ORAL("Oral Presentation"),
    POSTER("Poster Presentation");

    private final String displayName;

    PresentationType(String displayName) {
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
