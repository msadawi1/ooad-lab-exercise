package model;

import model.enums.PresentationType;
import java.time.LocalDateTime;
import java.util.UUID;

public class Submission {
    private String id;
    private String studentId;
    private String researchTitle;
    private String abstractText;
    private String supervisorName;
    private PresentationType presentationType;
    private String filePath;
    private String boardId;
    private LocalDateTime submissionDate;
    private String assignedSessionId;
    private int peoplesChoiceVotes;

    public Submission(String studentId, String researchTitle, String abstractText,
                      String supervisorName, PresentationType presentationType) {
        this.id = UUID.randomUUID().toString();
        this.studentId = studentId;
        this.researchTitle = researchTitle;
        this.abstractText = abstractText;
        this.supervisorName = supervisorName;
        this.presentationType = presentationType;
        this.submissionDate = LocalDateTime.now();
        this.peoplesChoiceVotes = 0;
    }

    public Submission(String id, String studentId, String researchTitle, String abstractText,
                      String supervisorName, PresentationType presentationType) {
        this.id = id;
        this.studentId = studentId;
        this.researchTitle = researchTitle;
        this.abstractText = abstractText;
        this.supervisorName = supervisorName;
        this.presentationType = presentationType;
        this.submissionDate = LocalDateTime.now();
        this.peoplesChoiceVotes = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getResearchTitle() {
        return researchTitle;
    }

    public void setResearchTitle(String researchTitle) {
        this.researchTitle = researchTitle;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public void setAbstractText(String abstractText) {
        this.abstractText = abstractText;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public PresentationType getPresentationType() {
        return presentationType;
    }

    public void setPresentationType(PresentationType presentationType) {
        this.presentationType = presentationType;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getBoardId() {
        return boardId;
    }

    public void setBoardId(String boardId) {
        this.boardId = boardId;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }

    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }

    public String getAssignedSessionId() {
        return assignedSessionId;
    }

    public void setAssignedSessionId(String assignedSessionId) {
        this.assignedSessionId = assignedSessionId;
    }

    public int getPeoplesChoiceVotes() {
        return peoplesChoiceVotes;
    }

    public void setPeoplesChoiceVotes(int peoplesChoiceVotes) {
        this.peoplesChoiceVotes = peoplesChoiceVotes;
    }

    public void incrementPeoplesChoiceVotes() {
        this.peoplesChoiceVotes++;
    }

    @Override
    public String toString() {
        return researchTitle + " (" + presentationType.getDisplayName() + ")";
    }
}
