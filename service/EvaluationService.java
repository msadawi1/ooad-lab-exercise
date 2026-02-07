package service;

import data.DataStore;
import model.*;
import java.util.List;

public class EvaluationService {
    private DataStore dataStore;

    public EvaluationService() {
        this.dataStore = DataStore.getInstance();
    }

    public Evaluation createEvaluation(String evaluatorId, String submissionId, String sessionId,
                                        int problemClarity, int methodology, int results,
                                        int presentation, String comments) {
        Evaluation existing = dataStore.getEvaluationByEvaluatorAndSubmission(evaluatorId, submissionId);
        if (existing != null) {
            existing.setScores(problemClarity, methodology, results, presentation);
            existing.setComments(comments);
            return existing;
        }

        Evaluation evaluation = new Evaluation(evaluatorId, submissionId, sessionId);
        evaluation.setScores(problemClarity, methodology, results, presentation);
        evaluation.setComments(comments);
        dataStore.addEvaluation(evaluation);
        return evaluation;
    }

    public void updateEvaluation(Evaluation evaluation) {
        dataStore.addEvaluation(evaluation);
    }

    public Evaluation getEvaluation(String id) {
        return dataStore.getEvaluation(id);
    }

    public List<Evaluation> getAllEvaluations() {
        return dataStore.getAllEvaluations();
    }

    public List<Evaluation> getEvaluationsBySubmission(String submissionId) {
        return dataStore.getEvaluationsBySubmission(submissionId);
    }

    public List<Evaluation> getEvaluationsByEvaluator(String evaluatorId) {
        return dataStore.getEvaluationsByEvaluator(evaluatorId);
    }

    public Evaluation getEvaluationByEvaluatorAndSubmission(String evaluatorId, String submissionId) {
        return dataStore.getEvaluationByEvaluatorAndSubmission(evaluatorId, submissionId);
    }

    public double calculateAverageScore(String submissionId) {
        List<Evaluation> evaluations = dataStore.getEvaluationsBySubmission(submissionId);
        if (evaluations.isEmpty()) {
            return 0.0;
        }

        double totalScore = 0.0;
        for (Evaluation eval : evaluations) {
            totalScore += eval.getTotalScore();
        }
        return totalScore / evaluations.size();
    }

    public boolean hasEvaluated(String evaluatorId, String submissionId) {
        return dataStore.getEvaluationByEvaluatorAndSubmission(evaluatorId, submissionId) != null;
    }

    public String getEvaluationSummary(String submissionId) {
        Submission submission = dataStore.getSubmission(submissionId);
        if (submission == null) {
            return "Submission not found.";
        }

        StringBuilder summary = new StringBuilder();
        User student = dataStore.getUser(submission.getStudentId());
        String studentName = student != null ? student.getName() : "Unknown";

        summary.append("=== EVALUATION SUMMARY ===\n\n");
        summary.append("Research Title: ").append(submission.getResearchTitle()).append("\n");
        summary.append("Presenter: ").append(studentName).append("\n");
        summary.append("Type: ").append(submission.getPresentationType().getDisplayName()).append("\n\n");

        List<Evaluation> evaluations = dataStore.getEvaluationsBySubmission(submissionId);
        if (evaluations.isEmpty()) {
            summary.append("No evaluations yet.\n");
        } else {
            for (Evaluation eval : evaluations) {
                User evaluator = dataStore.getUser(eval.getEvaluatorId());
                String evaluatorName = evaluator != null ? evaluator.getName() : "Unknown";

                summary.append("Evaluator: ").append(evaluatorName).append("\n");
                summary.append("  Problem Clarity: ").append(eval.getProblemClarityScore()).append("/10\n");
                summary.append("  Methodology: ").append(eval.getMethodologyScore()).append("/10\n");
                summary.append("  Results: ").append(eval.getResultsScore()).append("/10\n");
                summary.append("  Presentation: ").append(eval.getPresentationScore()).append("/10\n");
                summary.append("  Total Score: ").append(String.format("%.2f", eval.getTotalScore())).append("%\n");
                summary.append("  Comments: ").append(eval.getComments() != null ? eval.getComments() : "None").append("\n\n");
            }

            summary.append("Average Score: ").append(String.format("%.2f", calculateAverageScore(submissionId))).append("%\n");
        }

        return summary.toString();
    }

    public void deleteEvaluation(String id) {
        dataStore.removeEvaluation(id);
    }
}
