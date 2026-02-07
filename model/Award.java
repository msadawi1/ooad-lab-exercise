package model;

import model.enums.AwardType;
import java.time.LocalDate;
import java.util.UUID;

public class Award {
    private String id;
    private AwardType awardType;
    private String winnerSubmissionId;
    private String winnerName;
    private double score;
    private LocalDate ceremonyDate;

    public Award(AwardType awardType) {
        this.id = UUID.randomUUID().toString();
        this.awardType = awardType;
    }

    public Award(String id, AwardType awardType) {
        this.id = id;
        this.awardType = awardType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public AwardType getAwardType() {
        return awardType;
    }

    public void setAwardType(AwardType awardType) {
        this.awardType = awardType;
    }

    public String getWinnerSubmissionId() {
        return winnerSubmissionId;
    }

    public void setWinnerSubmissionId(String winnerSubmissionId) {
        this.winnerSubmissionId = winnerSubmissionId;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public LocalDate getCeremonyDate() {
        return ceremonyDate;
    }

    public void setCeremonyDate(LocalDate ceremonyDate) {
        this.ceremonyDate = ceremonyDate;
    }

    @Override
    public String toString() {
        return awardType.getDisplayName() + " - " + winnerName;
    }
}
