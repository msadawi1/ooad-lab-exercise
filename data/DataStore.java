package data;

import model.*;
import model.enums.*;
import java.util.*;

public class DataStore {
    private static DataStore instance;

    private Map<String, User> users;
    private Map<String, Submission> submissions;
    private Map<String, Session> sessions;
    private Map<String, Evaluation> evaluations;
    private Map<String, Award> awards;
    private User currentUser;

    private DataStore() {
        users = new HashMap<>();
        submissions = new HashMap<>();
        sessions = new HashMap<>();
        evaluations = new HashMap<>();
        awards = new HashMap<>();
        initializeSampleData();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    private void initializeSampleData() {
        // Create Coordinator (1)
        Coordinator coord1 = new Coordinator("coord-001", "Dr. Sarah Johnson", "sarah.johnson@fci.edu");
        users.put(coord1.getId(), coord1);

        // Create Evaluators (3)
        Evaluator eval1 = new Evaluator("eval-001", "Dr. Michael Chen", "michael.chen@fci.edu");
        Evaluator eval2 = new Evaluator("eval-002", "Dr. Lisa Wang", "lisa.wang@fci.edu");
        Evaluator eval3 = new Evaluator("eval-003", "Dr. James Brown", "james.brown@fci.edu");
        users.put(eval1.getId(), eval1);
        users.put(eval2.getId(), eval2);
        users.put(eval3.getId(), eval3);

        // Create Students (3)
        Student stud1 = new Student("stud-001", "Ahmad Rahman", "ahmad.rahman@student.fci.edu");
        Student stud2 = new Student("stud-002", "Mei Ling Tan", "meiling.tan@student.fci.edu");
        Student stud3 = new Student("stud-003", "John Smith", "john.smith@student.fci.edu");
        users.put(stud1.getId(), stud1);
        users.put(stud2.getId(), stud2);
        users.put(stud3.getId(), stud3);
    }

    // User methods
    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public User getUser(String id) {
        return users.get(id);
    }

    public User getUserByEmail(String email) {
        for (User user : users.values()) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public List<User> getUsersByRole(String role) {
        List<User> result = new ArrayList<>();
        for (User user : users.values()) {
            if (user.getRole().equalsIgnoreCase(role)) {
                result.add(user);
            }
        }
        return result;
    }

    public void removeUser(String id) {
        users.remove(id);
    }

    // Submission methods
    public void addSubmission(Submission submission) {
        submissions.put(submission.getId(), submission);
    }

    public Submission getSubmission(String id) {
        return submissions.get(id);
    }

    public List<Submission> getAllSubmissions() {
        return new ArrayList<>(submissions.values());
    }

    public Submission getSubmissionByStudent(String studentId) {
        for (Submission sub : submissions.values()) {
            if (sub.getStudentId().equals(studentId)) {
                return sub;
            }
        }
        return null;
    }

    public List<Submission> getSubmissionsByType(PresentationType type) {
        List<Submission> result = new ArrayList<>();
        for (Submission sub : submissions.values()) {
            if (sub.getPresentationType() == type) {
                result.add(sub);
            }
        }
        return result;
    }

    public List<Submission> getUnassignedSubmissions() {
        List<Submission> result = new ArrayList<>();
        for (Submission sub : submissions.values()) {
            if (sub.getAssignedSessionId() == null || sub.getAssignedSessionId().isEmpty()) {
                result.add(sub);
            }
        }
        return result;
    }

    public void removeSubmission(String id) {
        submissions.remove(id);
    }

    // Session methods
    public void addSession(Session session) {
        sessions.put(session.getId(), session);
    }

    public Session getSession(String id) {
        return sessions.get(id);
    }

    public List<Session> getAllSessions() {
        return new ArrayList<>(sessions.values());
    }

    public List<Session> getSessionsByType(SessionType type) {
        List<Session> result = new ArrayList<>();
        for (Session session : sessions.values()) {
            if (session.getSessionType() == type) {
                result.add(session);
            }
        }
        return result;
    }

    public void removeSession(String id) {
        sessions.remove(id);
    }

    // Evaluation methods
    public void addEvaluation(Evaluation evaluation) {
        evaluations.put(evaluation.getId(), evaluation);
    }

    public Evaluation getEvaluation(String id) {
        return evaluations.get(id);
    }

    public List<Evaluation> getAllEvaluations() {
        return new ArrayList<>(evaluations.values());
    }

    public List<Evaluation> getEvaluationsBySubmission(String submissionId) {
        List<Evaluation> result = new ArrayList<>();
        for (Evaluation eval : evaluations.values()) {
            if (eval.getSubmissionId().equals(submissionId)) {
                result.add(eval);
            }
        }
        return result;
    }

    public List<Evaluation> getEvaluationsByEvaluator(String evaluatorId) {
        List<Evaluation> result = new ArrayList<>();
        for (Evaluation eval : evaluations.values()) {
            if (eval.getEvaluatorId().equals(evaluatorId)) {
                result.add(eval);
            }
        }
        return result;
    }

    public Evaluation getEvaluationByEvaluatorAndSubmission(String evaluatorId, String submissionId) {
        for (Evaluation eval : evaluations.values()) {
            if (eval.getEvaluatorId().equals(evaluatorId) && eval.getSubmissionId().equals(submissionId)) {
                return eval;
            }
        }
        return null;
    }

    public void removeEvaluation(String id) {
        evaluations.remove(id);
    }

    // Award methods
    public void addAward(Award award) {
        awards.put(award.getId(), award);
    }

    public Award getAward(String id) {
        return awards.get(id);
    }

    public List<Award> getAllAwards() {
        return new ArrayList<>(awards.values());
    }

    public Award getAwardByType(AwardType type) {
        for (Award award : awards.values()) {
            if (award.getAwardType() == type) {
                return award;
            }
        }
        return null;
    }

    public void removeAward(String id) {
        awards.remove(id);
    }

    public void clearAwards() {
        awards.clear();
    }

    // Current user methods
    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }
}
