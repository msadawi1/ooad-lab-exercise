package service;

import data.DataStore;
import model.*;
import model.enums.AwardType;
import model.enums.PresentationType;
import java.time.LocalDate;
import java.util.List;

public class AwardService {
    private DataStore dataStore;
    private EvaluationService evaluationService;

    public AwardService() {
        this.dataStore = DataStore.getInstance();
        this.evaluationService = new EvaluationService();
    }

    public void computeAllWinners(LocalDate ceremonyDate) {
        dataStore.clearAwards();
        computeBestOral(ceremonyDate);
        computeBestPoster(ceremonyDate);
        computePeoplesChoice(ceremonyDate);
    }

    public Award computeBestOral(LocalDate ceremonyDate) {
        List<Submission> oralSubmissions = dataStore.getSubmissionsByType(PresentationType.ORAL);
        return computeBestForType(oralSubmissions, AwardType.BEST_ORAL, ceremonyDate);
    }

    public Award computeBestPoster(LocalDate ceremonyDate) {
        List<Submission> posterSubmissions = dataStore.getSubmissionsByType(PresentationType.POSTER);
        return computeBestForType(posterSubmissions, AwardType.BEST_POSTER, ceremonyDate);
    }

    private Award computeBestForType(List<Submission> submissions, AwardType awardType, LocalDate ceremonyDate) {
        Submission bestSubmission = null;
        double bestScore = -1;

        for (Submission sub : submissions) {
            double avgScore = evaluationService.calculateAverageScore(sub.getId());
            if (avgScore > bestScore) {
                bestScore = avgScore;
                bestSubmission = sub;
            }
        }

        if (bestSubmission != null && bestScore > 0) {
            Award award = new Award(awardType);
            award.setWinnerSubmissionId(bestSubmission.getId());
            User student = dataStore.getUser(bestSubmission.getStudentId());
            award.setWinnerName(student != null ? student.getName() : "Unknown");
            award.setScore(bestScore);
            award.setCeremonyDate(ceremonyDate);
            dataStore.addAward(award);
            return award;
        }
        return null;
    }

    public Award computePeoplesChoice(LocalDate ceremonyDate) {
        List<Submission> allSubmissions = dataStore.getAllSubmissions();
        Submission bestSubmission = null;
        int maxVotes = -1;

        for (Submission sub : allSubmissions) {
            if (sub.getPeoplesChoiceVotes() > maxVotes) {
                maxVotes = sub.getPeoplesChoiceVotes();
                bestSubmission = sub;
            }
        }

        if (bestSubmission != null && maxVotes > 0) {
            Award award = new Award(AwardType.PEOPLES_CHOICE);
            award.setWinnerSubmissionId(bestSubmission.getId());
            User student = dataStore.getUser(bestSubmission.getStudentId());
            award.setWinnerName(student != null ? student.getName() : "Unknown");
            award.setScore(maxVotes);
            award.setCeremonyDate(ceremonyDate);
            dataStore.addAward(award);
            return award;
        }
        return null;
    }

    public Award getAward(String id) {
        return dataStore.getAward(id);
    }

    public List<Award> getAllAwards() {
        return dataStore.getAllAwards();
    }

    public Award getAwardByType(AwardType type) {
        return dataStore.getAwardByType(type);
    }

    public String generateCeremonyAgenda(LocalDate ceremonyDate) {
        StringBuilder agenda = new StringBuilder();
        agenda.append("=========================================\n");
        agenda.append("    FCI POSTGRADUATE RESEARCH SEMINAR    \n");
        agenda.append("         AWARD CEREMONY AGENDA           \n");
        agenda.append("=========================================\n\n");
        agenda.append("Date: ").append(ceremonyDate).append("\n\n");

        agenda.append("PROGRAM:\n");
        agenda.append("-----------------------------------------\n");
        agenda.append("1. Opening Remarks by Dean\n");
        agenda.append("2. Summary of Research Presentations\n");
        agenda.append("3. Award Presentations:\n\n");

        Award bestOral = dataStore.getAwardByType(AwardType.BEST_ORAL);
        Award bestPoster = dataStore.getAwardByType(AwardType.BEST_POSTER);
        Award peoplesChoice = dataStore.getAwardByType(AwardType.PEOPLES_CHOICE);

        agenda.append("   a) BEST ORAL PRESENTATION\n");
        if (bestOral != null) {
            Submission sub = dataStore.getSubmission(bestOral.getWinnerSubmissionId());
            agenda.append("      Winner: ").append(bestOral.getWinnerName()).append("\n");
            agenda.append("      Research: ").append(sub != null ? sub.getResearchTitle() : "N/A").append("\n");
            agenda.append("      Score: ").append(String.format("%.2f", bestOral.getScore())).append("%\n\n");
        } else {
            agenda.append("      Winner: To be determined\n\n");
        }

        agenda.append("   b) BEST POSTER PRESENTATION\n");
        if (bestPoster != null) {
            Submission sub = dataStore.getSubmission(bestPoster.getWinnerSubmissionId());
            agenda.append("      Winner: ").append(bestPoster.getWinnerName()).append("\n");
            agenda.append("      Research: ").append(sub != null ? sub.getResearchTitle() : "N/A").append("\n");
            agenda.append("      Score: ").append(String.format("%.2f", bestPoster.getScore())).append("%\n\n");
        } else {
            agenda.append("      Winner: To be determined\n\n");
        }

        agenda.append("   c) PEOPLE'S CHOICE AWARD\n");
        if (peoplesChoice != null) {
            Submission sub = dataStore.getSubmission(peoplesChoice.getWinnerSubmissionId());
            agenda.append("      Winner: ").append(peoplesChoice.getWinnerName()).append("\n");
            agenda.append("      Research: ").append(sub != null ? sub.getResearchTitle() : "N/A").append("\n");
            agenda.append("      Votes: ").append((int) peoplesChoice.getScore()).append("\n\n");
        } else {
            agenda.append("      Winner: To be determined\n\n");
        }

        agenda.append("4. Closing Remarks\n");
        agenda.append("5. Refreshments\n\n");
        agenda.append("=========================================\n");

        return agenda.toString();
    }
}
