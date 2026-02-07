package ui;

import ui.student.StudentDashboard;
import ui.evaluator.EvaluatorDashboard;
import ui.coordinator.CoordinatorDashboard;
import model.User;
import service.UserService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private UserService userService;

    private LoginPanel loginPanel;
    private StudentDashboard studentDashboard;
    private EvaluatorDashboard evaluatorDashboard;
    private CoordinatorDashboard coordinatorDashboard;

    public static final String LOGIN_PANEL = "LOGIN";
    public static final String STUDENT_PANEL = "STUDENT";
    public static final String EVALUATOR_PANEL = "EVALUATOR";
    public static final String COORDINATOR_PANEL = "COORDINATOR";

    public MainFrame() {
        userService = new UserService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("FCI Seminar Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        loginPanel = new LoginPanel(this);
        studentDashboard = new StudentDashboard(this);
        evaluatorDashboard = new EvaluatorDashboard(this);
        coordinatorDashboard = new CoordinatorDashboard(this);

        mainPanel.add(loginPanel, LOGIN_PANEL);
        mainPanel.add(studentDashboard, STUDENT_PANEL);
        mainPanel.add(evaluatorDashboard, EVALUATOR_PANEL);
        mainPanel.add(coordinatorDashboard, COORDINATOR_PANEL);

        add(mainPanel);
        showPanel(LOGIN_PANEL);
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);

        if (panelName.equals(STUDENT_PANEL)) {
            studentDashboard.refreshData();
        } else if (panelName.equals(EVALUATOR_PANEL)) {
            evaluatorDashboard.refreshData();
        } else if (panelName.equals(COORDINATOR_PANEL)) {
            coordinatorDashboard.refreshData();
        }
    }

    public void login(User user) {
        if (user == null) return;

        switch (user.getRole().toLowerCase()) {
            case "student":
                showPanel(STUDENT_PANEL);
                break;
            case "evaluator":
                showPanel(EVALUATOR_PANEL);
                break;
            case "coordinator":
                showPanel(COORDINATOR_PANEL);
                break;
        }
    }

    public void logout() {
        userService.logout();
        showPanel(LOGIN_PANEL);
    }

    public UserService getUserService() {
        return userService;
    }
}
