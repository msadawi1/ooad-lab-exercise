package model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Evaluation {
    private String id;
    private String evaluatorId;
    private String submissionId;
    private String sessionId;
    private int problemClarityScore;
    private int methodologyScore;
    private int resultsScore;
    private int presentationScore;
    private String comments;
    private double totalScore;
    private LocalDateTime evaluationDate;

    public Evaluation(String evaluatorId, String submissionId, String sessionId) {
        this.id = UUID.randomUUID().toString();
        this.evaluatorId = evaluatorId;
        this.submissionId = submissionId;
        this.sessionId = sessionId;
        this.evaluationDate = LocalDateTime.now();
    }

    public Evaluation(String id, String evaluatorId, String submissionId, String sessionId) {
        this.id = id;
        this.evaluatorId = evaluatorId;
        this.submissionId = submissionId;
        this.sessionId = sessionId;
        this.evaluationDate = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(String evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(String submissionId) {
        this.submissionId = submissionId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public int getProblemClarityScore() {
        return problemClarityScore;
    }

    public void setProblemClarityScore(int problemClarityScore) {
        this.problemClarityScore = problemClarityScore;
        calculateTotalScore();
    }

    public int getMethodologyScore() {
        return methodologyScore;
    }

    public void setMethodologyScore(int methodologyScore) {
        this.methodologyScore = methodologyScore;
        calculateTotalScore();
    }

    public int getResultsScore() {
        return resultsScore;
    }

    public void setResultsScore(int resultsScore) {
        this.resultsScore = resultsScore;
        calculateTotalScore();
    }

    public int getPresentationScore() {
        return presentationScore;
    }

    public void setPresentationScore(int presentationScore) {
        this.presentationScore = presentationScore;
        calculateTotalScore();
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public LocalDateTime getEvaluationDate() {
        return evaluationDate;
    }

    public void setEvaluationDate(LocalDateTime evaluationDate) {
        this.evaluationDate = evaluationDate;
    }

    public void setScores(int problemClarity, int methodology, int results, int presentation) {
        this.problemClarityScore = problemClarity;
        this.methodologyScore = methodology;
        this.resultsScore = results;
        this.presentationScore = presentation;
        calculateTotalScore();
    }

    private void calculateTotalScore() {
        int sum = problemClarityScore + methodologyScore + resultsScore + presentationScore;
        this.totalScore = (sum / 40.0) * 100;
    }

    @Override
    public String toString() {
        return "Evaluation [Total: " + String.format("%.2f", totalScore) + "%]";
    }
}
