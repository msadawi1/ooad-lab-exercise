package model.enums;

public enum AwardType {
    BEST_ORAL("Best Oral Presentation"),
    BEST_POSTER("Best Poster Presentation"),
    PEOPLES_CHOICE("People's Choice Award");

    private final String displayName;

    AwardType(String displayName) {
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
