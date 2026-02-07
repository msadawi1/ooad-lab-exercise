package service;

import data.DataStore;
import model.*;
import model.enums.PresentationType;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportService {
    private DataStore dataStore;
    private SessionService sessionService;
    private EvaluationService evaluationService;

    public ReportService() {
        this.dataStore = DataStore.getInstance();
        this.sessionService = new SessionService();
        this.evaluationService = new EvaluationService();
    }

    public String generateScheduleReport() {
        return sessionService.getSessionSchedule();
    }

    public String generateEvaluationReport() {
        StringBuilder report = new StringBuilder();
        report.append("=========================================\n");
        report.append("      EVALUATION REPORT SUMMARY          \n");
        report.append("=========================================\n\n");
        report.append("Generated: ").append(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");

        List<Submission> submissions = dataStore.getAllSubmissions();

        report.append("--- ORAL PRESENTATIONS ---\n\n");
        for (Submission sub : submissions) {
            if (sub.getPresentationType() == PresentationType.ORAL) {
                appendSubmissionEvaluation(report, sub);
            }
        }

        report.append("\n--- POSTER PRESENTATIONS ---\n\n");
        for (Submission sub : submissions) {
            if (sub.getPresentationType() == PresentationType.POSTER) {
                appendSubmissionEvaluation(report, sub);
            }
        }

        return report.toString();
    }

    private void appendSubmissionEvaluation(StringBuilder report, Submission sub) {
        User student = dataStore.getUser(sub.getStudentId());
        String studentName = student != null ? student.getName() : "Unknown";

        report.append("Title: ").append(sub.getResearchTitle()).append("\n");
        report.append("Presenter: ").append(studentName).append("\n");
        report.append("Supervisor: ").append(sub.getSupervisorName()).append("\n");

        List<Evaluation> evaluations = dataStore.getEvaluationsBySubmission(sub.getId());
        if (evaluations.isEmpty()) {
            report.append("Status: Not yet evaluated\n");
        } else {
            double avgScore = evaluationService.calculateAverageScore(sub.getId());
            report.append("Number of Evaluations: ").append(evaluations.size()).append("\n");
            report.append("Average Score: ").append(String.format("%.2f", avgScore)).append("%\n");

            double avgProblem = 0, avgMethod = 0, avgResults = 0, avgPresent = 0;
            for (Evaluation eval : evaluations) {
                avgProblem += eval.getProblemClarityScore();
                avgMethod += eval.getMethodologyScore();
                avgResults += eval.getResultsScore();
                avgPresent += eval.getPresentationScore();
            }
            int count = evaluations.size();
            report.append("  Avg Problem Clarity: ").append(String.format("%.1f", avgProblem / count)).append("/10\n");
            report.append("  Avg Methodology: ").append(String.format("%.1f", avgMethod / count)).append("/10\n");
            report.append("  Avg Results: ").append(String.format("%.1f", avgResults / count)).append("/10\n");
            report.append("  Avg Presentation: ").append(String.format("%.1f", avgPresent / count)).append("/10\n");
        }

        report.append("People's Choice Votes: ").append(sub.getPeoplesChoiceVotes()).append("\n");
        report.append("\n");
    }

    public String generateStatisticsReport() {
        StringBuilder report = new StringBuilder();
        report.append("=========================================\n");
        report.append("         SEMINAR STATISTICS              \n");
        report.append("=========================================\n\n");

        List<User> students = dataStore.getUsersByRole("Student");
        List<User> evaluators = dataStore.getUsersByRole("Evaluator");
        List<Session> sessions = dataStore.getAllSessions();
        List<Submission> submissions = dataStore.getAllSubmissions();
        List<Evaluation> evaluations = dataStore.getAllEvaluations();

        report.append("PARTICIPANTS:\n");
        report.append("  Total Students: ").append(students.size()).append("\n");
        report.append("  Total Evaluators: ").append(evaluators.size()).append("\n\n");

        report.append("SESSIONS:\n");
        report.append("  Total Sessions: ").append(sessions.size()).append("\n");
        long oralSessions = sessions.stream()
                .filter(s -> s.getSessionType() == model.enums.SessionType.ORAL_SESSION).count();
        long posterSessions = sessions.stream()
                .filter(s -> s.getSessionType() == model.enums.SessionType.POSTER_SESSION).count();
        report.append("  Oral Sessions: ").append(oralSessions).append("\n");
        report.append("  Poster Sessions: ").append(posterSessions).append("\n\n");

        report.append("SUBMISSIONS:\n");
        report.append("  Total Submissions: ").append(submissions.size()).append("\n");
        long oralSubs = submissions.stream()
                .filter(s -> s.getPresentationType() == PresentationType.ORAL).count();
        long posterSubs = submissions.stream()
                .filter(s -> s.getPresentationType() == PresentationType.POSTER).count();
        long assignedSubs = submissions.stream()
                .filter(s -> s.getAssignedSessionId() != null).count();
        report.append("  Oral Presentations: ").append(oralSubs).append("\n");
        report.append("  Poster Presentations: ").append(posterSubs).append("\n");
        report.append("  Assigned to Sessions: ").append(assignedSubs).append("\n");
        report.append("  Unassigned: ").append(submissions.size() - assignedSubs).append("\n\n");

        report.append("EVALUATIONS:\n");
        report.append("  Total Evaluations: ").append(evaluations.size()).append("\n");
        if (!evaluations.isEmpty()) {
            double totalScore = evaluations.stream().mapToDouble(Evaluation::getTotalScore).sum();
            double avgScore = totalScore / evaluations.size();
            report.append("  Overall Average Score: ").append(String.format("%.2f", avgScore)).append("%\n");
        }

        return report.toString();
    }

    public boolean exportToText(String content, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(content);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String generateFullReport() {
        StringBuilder fullReport = new StringBuilder();
        fullReport.append(generateStatisticsReport());
        fullReport.append("\n\n");
        fullReport.append(generateScheduleReport());
        fullReport.append("\n");
        fullReport.append(generateEvaluationReport());
        return fullReport.toString();
    }
}
