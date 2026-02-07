package model;

import java.util.ArrayList;
import java.util.List;

public class Evaluator extends User {
    private List<String> assignedSessionIds;

    public Evaluator(String name, String email) {
        super(name, email, "Evaluator");
        this.assignedSessionIds = new ArrayList<>();
    }

    public Evaluator(String id, String name, String email) {
        super(id, name, email, "Evaluator");
        this.assignedSessionIds = new ArrayList<>();
    }

    public List<String> getAssignedSessionIds() {
        return assignedSessionIds;
    }

    public void setAssignedSessionIds(List<String> assignedSessionIds) {
        this.assignedSessionIds = assignedSessionIds;
    }

    public void addAssignedSession(String sessionId) {
        if (!assignedSessionIds.contains(sessionId)) {
            assignedSessionIds.add(sessionId);
        }
    }

    public void removeAssignedSession(String sessionId) {
        assignedSessionIds.remove(sessionId);
    }
}
