package service;

import data.DataStore;
import model.*;
import model.enums.PresentationType;
import java.util.List;

public class SubmissionService {
    private DataStore dataStore;

    public SubmissionService() {
        this.dataStore = DataStore.getInstance();
    }

    public Submission createSubmission(String studentId, String researchTitle, String abstractText,
                                        String supervisorName, PresentationType presentationType) {
        Submission submission = new Submission(studentId, researchTitle, abstractText,
                supervisorName, presentationType);
        dataStore.addSubmission(submission);

        User user = dataStore.getUser(studentId);
        if (user instanceof Student) {
            ((Student) user).setSubmissionId(submission.getId());
        }

        return submission;
    }

    public void updateSubmission(Submission submission) {
        dataStore.addSubmission(submission);
    }

    public Submission getSubmission(String id) {
        return dataStore.getSubmission(id);
    }

    public Submission getSubmissionByStudent(String studentId) {
        return dataStore.getSubmissionByStudent(studentId);
    }

    public List<Submission> getAllSubmissions() {
        return dataStore.getAllSubmissions();
    }

    public List<Submission> getSubmissionsByType(PresentationType type) {
        return dataStore.getSubmissionsByType(type);
    }

    public List<Submission> getUnassignedSubmissions() {
        return dataStore.getUnassignedSubmissions();
    }

    public void uploadFile(String submissionId, String filePath) {
        Submission submission = dataStore.getSubmission(submissionId);
        if (submission != null) {
            submission.setFilePath(filePath);
        }
    }

    public void setBoardId(String submissionId, String boardId) {
        Submission submission = dataStore.getSubmission(submissionId);
        if (submission != null) {
            submission.setBoardId(boardId);
        }
    }

    public void assignToSession(String submissionId, String sessionId) {
        Submission submission = dataStore.getSubmission(submissionId);
        Session session = dataStore.getSession(sessionId);
        if (submission != null && session != null) {
            submission.setAssignedSessionId(sessionId);
            session.addSubmission(submissionId);
        }
    }

    public void unassignFromSession(String submissionId) {
        Submission submission = dataStore.getSubmission(submissionId);
        if (submission != null && submission.getAssignedSessionId() != null) {
            Session session = dataStore.getSession(submission.getAssignedSessionId());
            if (session != null) {
                session.removeSubmission(submissionId);
            }
            submission.setAssignedSessionId(null);
        }
    }

    public void incrementPeoplesChoiceVotes(String submissionId) {
        Submission submission = dataStore.getSubmission(submissionId);
        if (submission != null) {
            submission.incrementPeoplesChoiceVotes();
        }
    }

    public void deleteSubmission(String id) {
        Submission submission = dataStore.getSubmission(id);
        if (submission != null) {
            User user = dataStore.getUser(submission.getStudentId());
            if (user instanceof Student) {
                ((Student) user).setSubmissionId(null);
            }
            if (submission.getAssignedSessionId() != null) {
                Session session = dataStore.getSession(submission.getAssignedSessionId());
                if (session != null) {
                    session.removeSubmission(id);
                }
            }
            dataStore.removeSubmission(id);
        }
    }
}
