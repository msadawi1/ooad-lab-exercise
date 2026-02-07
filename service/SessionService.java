package service;

import data.DataStore;
import model.*;
import model.enums.SessionType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SessionService {
    private DataStore dataStore;

    public SessionService() {
        this.dataStore = DataStore.getInstance();
    }

    public Session createSession(String sessionName, LocalDate date, LocalTime startTime,
                                  LocalTime endTime, String venue, SessionType sessionType) {
        Session session = new Session(sessionName, date, startTime, endTime, venue, sessionType);
        dataStore.addSession(session);
        return session;
    }

    public void updateSession(Session session) {
        dataStore.addSession(session);
    }

    public Session getSession(String id) {
        return dataStore.getSession(id);
    }

    public List<Session> getAllSessions() {
        return dataStore.getAllSessions();
    }

    public List<Session> getSessionsByType(SessionType type) {
        return dataStore.getSessionsByType(type);
    }

    public void assignEvaluator(String sessionId, String evaluatorId) {
        Session session = dataStore.getSession(sessionId);
        User user = dataStore.getUser(evaluatorId);
        if (session != null && user instanceof Evaluator) {
            session.addEvaluator(evaluatorId);
            ((Evaluator) user).addAssignedSession(sessionId);
        }
    }

    public void unassignEvaluator(String sessionId, String evaluatorId) {
        Session session = dataStore.getSession(sessionId);
        User user = dataStore.getUser(evaluatorId);
        if (session != null && user instanceof Evaluator) {
            session.removeEvaluator(evaluatorId);
            ((Evaluator) user).removeAssignedSession(sessionId);
        }
    }

    public void assignPresenter(String sessionId, String submissionId) {
        Session session = dataStore.getSession(sessionId);
        Submission submission = dataStore.getSubmission(submissionId);
        if (session != null && submission != null) {
            if (submission.getAssignedSessionId() != null) {
                Session oldSession = dataStore.getSession(submission.getAssignedSessionId());
                if (oldSession != null) {
                    oldSession.removeSubmission(submissionId);
                }
            }
            session.addSubmission(submissionId);
            submission.setAssignedSessionId(sessionId);
        }
    }

    public void unassignPresenter(String sessionId, String submissionId) {
        Session session = dataStore.getSession(sessionId);
        Submission submission = dataStore.getSubmission(submissionId);
        if (session != null && submission != null) {
            session.removeSubmission(submissionId);
            submission.setAssignedSessionId(null);
        }
    }

    public List<Submission> getSessionSubmissions(String sessionId) {
        Session session = dataStore.getSession(sessionId);
        List<Submission> submissions = new ArrayList<>();
        if (session != null) {
            for (String subId : session.getAssignedSubmissionIds()) {
                Submission sub = dataStore.getSubmission(subId);
                if (sub != null) {
                    submissions.add(sub);
                }
            }
        }
        return submissions;
    }

    public List<Evaluator> getSessionEvaluators(String sessionId) {
        Session session = dataStore.getSession(sessionId);
        List<Evaluator> evaluators = new ArrayList<>();
        if (session != null) {
            for (String evalId : session.getAssignedEvaluatorIds()) {
                User user = dataStore.getUser(evalId);
                if (user instanceof Evaluator) {
                    evaluators.add((Evaluator) user);
                }
            }
        }
        return evaluators;
    }

    public List<Session> getSessionsForEvaluator(String evaluatorId) {
        User user = dataStore.getUser(evaluatorId);
        List<Session> sessions = new ArrayList<>();
        if (user instanceof Evaluator) {
            for (String sessionId : ((Evaluator) user).getAssignedSessionIds()) {
                Session session = dataStore.getSession(sessionId);
                if (session != null) {
                    sessions.add(session);
                }
            }
        }
        return sessions;
    }

    public String getSessionSchedule() {
        StringBuilder schedule = new StringBuilder();
        schedule.append("=== SEMINAR SCHEDULE ===\n\n");

        List<Session> allSessions = dataStore.getAllSessions();
        allSessions.sort((s1, s2) -> {
            int dateCompare = s1.getDate().compareTo(s2.getDate());
            if (dateCompare != 0) return dateCompare;
            return s1.getStartTime().compareTo(s2.getStartTime());
        });

        for (Session session : allSessions) {
            schedule.append("Session: ").append(session.getSessionName()).append("\n");
            schedule.append("Date: ").append(session.getDate()).append("\n");
            schedule.append("Time: ").append(session.getStartTime()).append(" - ").append(session.getEndTime()).append("\n");
            schedule.append("Venue: ").append(session.getVenue()).append("\n");
            schedule.append("Type: ").append(session.getSessionType().getDisplayName()).append("\n");

            schedule.append("Evaluators: ");
            List<Evaluator> evaluators = getSessionEvaluators(session.getId());
            if (evaluators.isEmpty()) {
                schedule.append("None assigned\n");
            } else {
                for (int i = 0; i < evaluators.size(); i++) {
                    if (i > 0) schedule.append(", ");
                    schedule.append(evaluators.get(i).getName());
                }
                schedule.append("\n");
            }

            schedule.append("Presenters:\n");
            List<Submission> submissions = getSessionSubmissions(session.getId());
            if (submissions.isEmpty()) {
                schedule.append("  None assigned\n");
            } else {
                for (Submission sub : submissions) {
                    User student = dataStore.getUser(sub.getStudentId());
                    String studentName = student != null ? student.getName() : "Unknown";
                    schedule.append("  - ").append(studentName).append(": ").append(sub.getResearchTitle()).append("\n");
                }
            }
            schedule.append("\n");
        }

        return schedule.toString();
    }

    public void deleteSession(String id) {
        Session session = dataStore.getSession(id);
        if (session != null) {
            for (String evalId : session.getAssignedEvaluatorIds()) {
                User user = dataStore.getUser(evalId);
                if (user instanceof Evaluator) {
                    ((Evaluator) user).removeAssignedSession(id);
                }
            }
            for (String subId : session.getAssignedSubmissionIds()) {
                Submission sub = dataStore.getSubmission(subId);
                if (sub != null) {
                    sub.setAssignedSessionId(null);
                }
            }
            dataStore.removeSession(id);
        }
    }
}
