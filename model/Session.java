package model;

import model.enums.SessionType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Session {
    private String id;
    private String sessionName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String venue;
    private SessionType sessionType;
    private List<String> assignedEvaluatorIds;
    private List<String> assignedSubmissionIds;

    public Session(String sessionName, LocalDate date, LocalTime startTime,
                   LocalTime endTime, String venue, SessionType sessionType) {
        this.id = UUID.randomUUID().toString();
        this.sessionName = sessionName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.sessionType = sessionType;
        this.assignedEvaluatorIds = new ArrayList<>();
        this.assignedSubmissionIds = new ArrayList<>();
    }

    public Session(String id, String sessionName, LocalDate date, LocalTime startTime,
                   LocalTime endTime, String venue, SessionType sessionType) {
        this.id = id;
        this.sessionName = sessionName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.sessionType = sessionType;
        this.assignedEvaluatorIds = new ArrayList<>();
        this.assignedSubmissionIds = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSessionName() {
        return sessionName;
    }

    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public SessionType getSessionType() {
        return sessionType;
    }

    public void setSessionType(SessionType sessionType) {
        this.sessionType = sessionType;
    }

    public List<String> getAssignedEvaluatorIds() {
        return assignedEvaluatorIds;
    }

    public void setAssignedEvaluatorIds(List<String> assignedEvaluatorIds) {
        this.assignedEvaluatorIds = assignedEvaluatorIds;
    }

    public List<String> getAssignedSubmissionIds() {
        return assignedSubmissionIds;
    }

    public void setAssignedSubmissionIds(List<String> assignedSubmissionIds) {
        this.assignedSubmissionIds = assignedSubmissionIds;
    }

    public void addEvaluator(String evaluatorId) {
        if (!assignedEvaluatorIds.contains(evaluatorId)) {
            assignedEvaluatorIds.add(evaluatorId);
        }
    }

    public void removeEvaluator(String evaluatorId) {
        assignedEvaluatorIds.remove(evaluatorId);
    }

    public void addSubmission(String submissionId) {
        if (!assignedSubmissionIds.contains(submissionId)) {
            assignedSubmissionIds.add(submissionId);
        }
    }

    public void removeSubmission(String submissionId) {
        assignedSubmissionIds.remove(submissionId);
    }

    @Override
    public String toString() {
        return sessionName + " (" + date + " " + startTime + "-" + endTime + ")";
    }
}
