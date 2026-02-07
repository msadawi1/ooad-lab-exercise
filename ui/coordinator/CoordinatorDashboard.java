package ui.coordinator;

import ui.MainFrame;
import model.*;
import model.enums.*;
import service.*;
import data.DataStore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class CoordinatorDashboard extends JPanel {
    private MainFrame mainFrame;
    private UserService userService;
    private SessionService sessionService;
    private SubmissionService submissionService;
    private EvaluationService evaluationService;
    private AwardService awardService;
    private ReportService reportService;

    private JTabbedPane tabbedPane;

    // Session Management
    private JTable sessionsTable;
    private DefaultTableModel sessionsTableModel;
    private JTextField sessionNameField;
    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField venueField;
    private JComboBox<SessionType> sessionTypeCombo;

    // Assignment Panel
    private JComboBox<String> sessionSelectCombo;
    private JTable unassignedSubmissionsTable;
    private DefaultTableModel unassignedSubmissionsModel;
    private JTable assignedSubmissionsTable;
    private DefaultTableModel assignedSubmissionsModel;
    private JComboBox<String> evaluatorCombo;
    private JTable sessionEvaluatorsTable;
    private DefaultTableModel sessionEvaluatorsModel;

    // Award Panel
    private JTable submissionsVotesTable;
    private DefaultTableModel submissionsVotesModel;
    private JTextArea ceremonyAgendaArea;

    // Reports Panel
    private JTextArea reportArea;

    // Dashboard stat labels (for refresh)
    private JLabel studentsCountLabel;
    private JLabel evaluatorsCountLabel;
    private JLabel sessionsCountLabel;
    private JLabel submissionsCountLabel;

    // Font constants
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 15);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font TAB_FONT = new Font("Arial", Font.PLAIN, 16);

    public CoordinatorDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.userService = new UserService();
        this.sessionService = new SessionService();
        this.submissionService = new SubmissionService();
        this.evaluationService = new EvaluationService();
        this.awardService = new AwardService();
        this.reportService = new ReportService();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(TAB_FONT);

        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Session Management", createSessionManagementPanel());
        tabbedPane.addTab("Assignments", createAssignmentPanel());
        tabbedPane.addTab("Awards", createAwardPanel());
        tabbedPane.addTab("Reports", createReportsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(139, 69, 19));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Coordinator Dashboard");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(BUTTON_FONT);
        refreshButton.addActionListener(e -> refreshData());
        rightPanel.add(refreshButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(BUTTON_FONT);
        logoutButton.addActionListener(e -> mainFrame.logout());
        rightPanel.add(logoutButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Statistics cards with stored label references
        studentsCountLabel = new JLabel("0");
        evaluatorsCountLabel = new JLabel("0");
        sessionsCountLabel = new JLabel("0");
        submissionsCountLabel = new JLabel("0");

        panel.add(createStatCard("Total Students", studentsCountLabel));
        panel.add(createStatCard("Total Evaluators", evaluatorsCountLabel));
        panel.add(createStatCard("Total Sessions", sessionsCountLabel));
        panel.add(createStatCard("Total Submissions", submissionsCountLabel));

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(titleLabel, BorderLayout.NORTH);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 48));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setForeground(new Color(70, 130, 180));
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createSessionManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Sessions table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Seminar Sessions"));

        String[] columns = {"Name", "Date", "Time", "Venue", "Type", "Presenters", "Evaluators"};
        sessionsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sessionsTable = new JTable(sessionsTableModel);
        sessionsTable.setFont(FIELD_FONT);
        sessionsTable.setRowHeight(30);
        sessionsTable.getTableHeader().setFont(LABEL_FONT);
        JScrollPane tableScroll = new JScrollPane(sessionsTable);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        JButton deleteSessionBtn = new JButton("Delete Selected Session");
        deleteSessionBtn.setFont(BUTTON_FONT);
        deleteSessionBtn.addActionListener(e -> deleteSelectedSession());
        JPanel tableButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tableButtonPanel.add(deleteSessionBtn);
        tablePanel.add(tableButtonPanel, BorderLayout.SOUTH);

        // Create session form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Create New Session"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lbl1 = new JLabel("Session Name:");
        lbl1.setFont(LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lbl1, gbc);
        sessionNameField = new JTextField(20);
        sessionNameField.setFont(FIELD_FONT);
        gbc.gridx = 1;
        formPanel.add(sessionNameField, gbc);

        JLabel lbl2 = new JLabel("Date (YYYY-MM-DD):");
        lbl2.setFont(LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lbl2, gbc);
        dateField = new JTextField(20);
        dateField.setFont(FIELD_FONT);
        dateField.setText(LocalDate.now().plusMonths(1).toString());
        gbc.gridx = 1;
        formPanel.add(dateField, gbc);

        JLabel lbl3 = new JLabel("Start Time (HH:MM):");
        lbl3.setFont(LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lbl3, gbc);
        startTimeField = new JTextField(20);
        startTimeField.setFont(FIELD_FONT);
        startTimeField.setText("09:00");
        gbc.gridx = 1;
        formPanel.add(startTimeField, gbc);

        JLabel lbl4 = new JLabel("End Time (HH:MM):");
        lbl4.setFont(LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lbl4, gbc);
        endTimeField = new JTextField(20);
        endTimeField.setFont(FIELD_FONT);
        endTimeField.setText("12:00");
        gbc.gridx = 1;
        formPanel.add(endTimeField, gbc);

        JLabel lbl5 = new JLabel("Venue:");
        lbl5.setFont(LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lbl5, gbc);
        venueField = new JTextField(20);
        venueField.setFont(FIELD_FONT);
        gbc.gridx = 1;
        formPanel.add(venueField, gbc);

        JLabel lbl6 = new JLabel("Session Type:");
        lbl6.setFont(LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(lbl6, gbc);
        sessionTypeCombo = new JComboBox<>(SessionType.values());
        sessionTypeCombo.setFont(FIELD_FONT);
        gbc.gridx = 1;
        formPanel.add(sessionTypeCombo, gbc);

        JButton createButton = new JButton("Create Session");
        createButton.setFont(BUTTON_FONT);
        createButton.addActionListener(e -> createSession());
        gbc.gridx = 1; gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(createButton, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, formPanel);
        splitPane.setResizeWeight(0.6);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAssignmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Session selector
        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel selectLbl = new JLabel("Select Session:");
        selectLbl.setFont(LABEL_FONT);
        selectorPanel.add(selectLbl);
        sessionSelectCombo = new JComboBox<>();
        sessionSelectCombo.setFont(FIELD_FONT);
        sessionSelectCombo.setPreferredSize(new Dimension(300, 30));
        sessionSelectCombo.addActionListener(e -> loadAssignmentData());
        selectorPanel.add(sessionSelectCombo);
        panel.add(selectorPanel, BorderLayout.NORTH);

        // Main content with tabs for presenter and evaluator assignment
        JTabbedPane assignmentTabs = new JTabbedPane();
        assignmentTabs.setFont(TAB_FONT);

        // Presenter assignment
        JPanel presenterPanel = new JPanel(new BorderLayout());
        presenterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel presenterTablesPanel = new JPanel(new GridLayout(1, 2, 10, 0));

        // Unassigned submissions
        JPanel unassignedPanel = new JPanel(new BorderLayout());
        unassignedPanel.setBorder(BorderFactory.createTitledBorder("Unassigned Submissions"));
        String[] unassignedCols = {"Title", "Student", "Type"};
        unassignedSubmissionsModel = new DefaultTableModel(unassignedCols, 0);
        unassignedSubmissionsTable = new JTable(unassignedSubmissionsModel);
        unassignedSubmissionsTable.setFont(FIELD_FONT);
        unassignedSubmissionsTable.setRowHeight(30);
        unassignedSubmissionsTable.getTableHeader().setFont(LABEL_FONT);
        unassignedPanel.add(new JScrollPane(unassignedSubmissionsTable), BorderLayout.CENTER);

        JButton assignPresenterBtn = new JButton("Assign to Session >>");
        assignPresenterBtn.setFont(BUTTON_FONT);
        assignPresenterBtn.addActionListener(e -> assignPresenterToSession());
        JPanel assignBtnPanel = new JPanel();
        assignBtnPanel.add(assignPresenterBtn);
        unassignedPanel.add(assignBtnPanel, BorderLayout.SOUTH);

        // Assigned submissions
        JPanel assignedPanel = new JPanel(new BorderLayout());
        assignedPanel.setBorder(BorderFactory.createTitledBorder("Assigned to Session"));
        String[] assignedCols = {"Title", "Student", "Type"};
        assignedSubmissionsModel = new DefaultTableModel(assignedCols, 0);
        assignedSubmissionsTable = new JTable(assignedSubmissionsModel);
        assignedSubmissionsTable.setFont(FIELD_FONT);
        assignedSubmissionsTable.setRowHeight(30);
        assignedSubmissionsTable.getTableHeader().setFont(LABEL_FONT);
        assignedPanel.add(new JScrollPane(assignedSubmissionsTable), BorderLayout.CENTER);

        JButton unassignPresenterBtn = new JButton("<< Remove from Session");
        unassignPresenterBtn.setFont(BUTTON_FONT);
        unassignPresenterBtn.addActionListener(e -> unassignPresenterFromSession());
        JPanel unassignBtnPanel = new JPanel();
        unassignBtnPanel.add(unassignPresenterBtn);
        assignedPanel.add(unassignBtnPanel, BorderLayout.SOUTH);

        presenterTablesPanel.add(unassignedPanel);
        presenterTablesPanel.add(assignedPanel);
        presenterPanel.add(presenterTablesPanel, BorderLayout.CENTER);

        // Evaluator assignment
        JPanel evaluatorPanel = new JPanel(new BorderLayout());
        evaluatorPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel evalAssignPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel evalLbl = new JLabel("Select Evaluator:");
        evalLbl.setFont(LABEL_FONT);
        evalAssignPanel.add(evalLbl);
        evaluatorCombo = new JComboBox<>();
        evaluatorCombo.setFont(FIELD_FONT);
        evaluatorCombo.setPreferredSize(new Dimension(250, 30));
        evalAssignPanel.add(evaluatorCombo);

        JButton assignEvalBtn = new JButton("Assign to Session");
        assignEvalBtn.setFont(BUTTON_FONT);
        assignEvalBtn.addActionListener(e -> assignEvaluatorToSession());
        evalAssignPanel.add(assignEvalBtn);

        evaluatorPanel.add(evalAssignPanel, BorderLayout.NORTH);

        JPanel evalTablePanel = new JPanel(new BorderLayout());
        evalTablePanel.setBorder(BorderFactory.createTitledBorder("Assigned Evaluators"));
        String[] evalCols = {"Name", "Email"};
        sessionEvaluatorsModel = new DefaultTableModel(evalCols, 0);
        sessionEvaluatorsTable = new JTable(sessionEvaluatorsModel);
        sessionEvaluatorsTable.setFont(FIELD_FONT);
        sessionEvaluatorsTable.setRowHeight(30);
        sessionEvaluatorsTable.getTableHeader().setFont(LABEL_FONT);
        evalTablePanel.add(new JScrollPane(sessionEvaluatorsTable), BorderLayout.CENTER);

        JButton removeEvalBtn = new JButton("Remove Selected Evaluator");
        removeEvalBtn.setFont(BUTTON_FONT);
        removeEvalBtn.addActionListener(e -> removeEvaluatorFromSession());
        JPanel removeEvalBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        removeEvalBtnPanel.add(removeEvalBtn);
        evalTablePanel.add(removeEvalBtnPanel, BorderLayout.SOUTH);

        evaluatorPanel.add(evalTablePanel, BorderLayout.CENTER);

        assignmentTabs.addTab("Assign Presenters", presenterPanel);
        assignmentTabs.addTab("Assign Evaluators", evaluatorPanel);

        panel.add(assignmentTabs, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAwardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Votes management
        JPanel votesPanel = new JPanel(new BorderLayout());
        votesPanel.setBorder(BorderFactory.createTitledBorder("People's Choice Voting"));

        String[] votesCols = {"Title", "Student", "Type", "Avg Score", "Votes"};
        submissionsVotesModel = new DefaultTableModel(votesCols, 0);
        submissionsVotesTable = new JTable(submissionsVotesModel);
        submissionsVotesTable.setFont(FIELD_FONT);
        submissionsVotesTable.setRowHeight(30);
        submissionsVotesTable.getTableHeader().setFont(LABEL_FONT);
        votesPanel.add(new JScrollPane(submissionsVotesTable), BorderLayout.CENTER);

        JPanel votesButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addVoteBtn = new JButton("Add Vote to Selected");
        addVoteBtn.setFont(BUTTON_FONT);
        addVoteBtn.addActionListener(e -> addVoteToSelected());
        votesButtonPanel.add(addVoteBtn);

        JButton computeWinnersBtn = new JButton("Compute Winners");
        computeWinnersBtn.setFont(BUTTON_FONT);
        computeWinnersBtn.setBackground(new Color(255, 165, 0));
        computeWinnersBtn.addActionListener(e -> computeWinners());
        votesButtonPanel.add(computeWinnersBtn);

        votesPanel.add(votesButtonPanel, BorderLayout.SOUTH);

        // Ceremony agenda
        JPanel agendaPanel = new JPanel(new BorderLayout());
        agendaPanel.setBorder(BorderFactory.createTitledBorder("Award Ceremony Agenda"));

        ceremonyAgendaArea = new JTextArea();
        ceremonyAgendaArea.setEditable(false);
        ceremonyAgendaArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        agendaPanel.add(new JScrollPane(ceremonyAgendaArea), BorderLayout.CENTER);

        JButton generateAgendaBtn = new JButton("Generate Agenda");
        generateAgendaBtn.setFont(BUTTON_FONT);
        generateAgendaBtn.addActionListener(e -> generateCeremonyAgenda());
        JPanel agendaBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        agendaBtnPanel.add(generateAgendaBtn);
        agendaPanel.add(agendaBtnPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, votesPanel, agendaPanel);
        splitPane.setResizeWeight(0.5);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Report buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton scheduleBtn = new JButton("Schedule Report");
        scheduleBtn.setFont(BUTTON_FONT);
        scheduleBtn.addActionListener(e -> showScheduleReport());
        buttonPanel.add(scheduleBtn);

        JButton evaluationBtn = new JButton("Evaluation Report");
        evaluationBtn.setFont(BUTTON_FONT);
        evaluationBtn.addActionListener(e -> showEvaluationReport());
        buttonPanel.add(evaluationBtn);

        JButton statisticsBtn = new JButton("Statistics Report");
        statisticsBtn.setFont(BUTTON_FONT);
        statisticsBtn.addActionListener(e -> showStatisticsReport());
        buttonPanel.add(statisticsBtn);

        JButton fullReportBtn = new JButton("Full Report");
        fullReportBtn.setFont(BUTTON_FONT);
        fullReportBtn.addActionListener(e -> showFullReport());
        buttonPanel.add(fullReportBtn);

        JButton exportBtn = new JButton("Export to File");
        exportBtn.setFont(BUTTON_FONT);
        exportBtn.setBackground(new Color(60, 179, 113));
        exportBtn.addActionListener(e -> exportReport());
        buttonPanel.add(exportBtn);

        panel.add(buttonPanel, BorderLayout.NORTH);

        // Report display
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(reportArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Session Management Methods
    private void createSession() {
        try {
            String name = sessionNameField.getText().trim();
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalTime startTime = LocalTime.parse(startTimeField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            LocalTime endTime = LocalTime.parse(endTimeField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            String venue = venueField.getText().trim();
            SessionType type = (SessionType) sessionTypeCombo.getSelectedItem();

            if (name.isEmpty() || venue.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            sessionService.createSession(name, date, startTime, endTime, venue, type);
            JOptionPane.showMessageDialog(this, "Session created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            sessionNameField.setText("");
            venueField.setText("");
            refreshData();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date/time format. Use YYYY-MM-DD for date and HH:MM for time.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSession() {
        int selectedRow = sessionsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a session to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this session?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            List<Session> sessions = sessionService.getAllSessions();
            if (selectedRow < sessions.size()) {
                sessionService.deleteSession(sessions.get(selectedRow).getId());
                refreshData();
            }
        }
    }

    // Assignment Methods
    private void loadAssignmentData() {
        if (sessionSelectCombo.getSelectedItem() == null) return;

        String selectedSessionName = (String) sessionSelectCombo.getSelectedItem();
        Session selectedSession = null;

        for (Session s : sessionService.getAllSessions()) {
            if (s.getSessionName().equals(selectedSessionName)) {
                selectedSession = s;
                break;
            }
        }

        if (selectedSession == null) return;

        // Load unassigned submissions
        unassignedSubmissionsModel.setRowCount(0);
        for (Submission sub : submissionService.getUnassignedSubmissions()) {
            User student = DataStore.getInstance().getUser(sub.getStudentId());
            String studentName = student != null ? student.getName() : "Unknown";
            unassignedSubmissionsModel.addRow(new Object[]{
                    sub.getResearchTitle(),
                    studentName,
                    sub.getPresentationType().getDisplayName()
            });
        }

        // Load assigned submissions
        assignedSubmissionsModel.setRowCount(0);
        for (Submission sub : sessionService.getSessionSubmissions(selectedSession.getId())) {
            User student = DataStore.getInstance().getUser(sub.getStudentId());
            String studentName = student != null ? student.getName() : "Unknown";
            assignedSubmissionsModel.addRow(new Object[]{
                    sub.getResearchTitle(),
                    studentName,
                    sub.getPresentationType().getDisplayName()
            });
        }

        // Load assigned evaluators
        sessionEvaluatorsModel.setRowCount(0);
        for (Evaluator eval : sessionService.getSessionEvaluators(selectedSession.getId())) {
            sessionEvaluatorsModel.addRow(new Object[]{eval.getName(), eval.getEmail()});
        }
    }

    private void assignPresenterToSession() {
        int selectedRow = unassignedSubmissionsTable.getSelectedRow();
        if (selectedRow < 0 || sessionSelectCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a submission and session.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedSessionName = (String) sessionSelectCombo.getSelectedItem();
        Session selectedSession = null;
        for (Session s : sessionService.getAllSessions()) {
            if (s.getSessionName().equals(selectedSessionName)) {
                selectedSession = s;
                break;
            }
        }

        if (selectedSession == null) return;

        List<Submission> unassigned = submissionService.getUnassignedSubmissions();
        if (selectedRow < unassigned.size()) {
            Submission sub = unassigned.get(selectedRow);
            sessionService.assignPresenter(selectedSession.getId(), sub.getId());
            loadAssignmentData();
        }
    }

    private void unassignPresenterFromSession() {
        int selectedRow = assignedSubmissionsTable.getSelectedRow();
        if (selectedRow < 0 || sessionSelectCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a submission to remove.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedSessionName = (String) sessionSelectCombo.getSelectedItem();
        Session selectedSession = null;
        for (Session s : sessionService.getAllSessions()) {
            if (s.getSessionName().equals(selectedSessionName)) {
                selectedSession = s;
                break;
            }
        }

        if (selectedSession == null) return;

        List<Submission> assigned = sessionService.getSessionSubmissions(selectedSession.getId());
        if (selectedRow < assigned.size()) {
            Submission sub = assigned.get(selectedRow);
            sessionService.unassignPresenter(selectedSession.getId(), sub.getId());
            loadAssignmentData();
        }
    }

    private void assignEvaluatorToSession() {
        if (evaluatorCombo.getSelectedItem() == null || sessionSelectCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select an evaluator and session.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedSessionName = (String) sessionSelectCombo.getSelectedItem();
        String selectedEvaluatorName = (String) evaluatorCombo.getSelectedItem();

        Session selectedSession = null;
        for (Session s : sessionService.getAllSessions()) {
            if (s.getSessionName().equals(selectedSessionName)) {
                selectedSession = s;
                break;
            }
        }

        Evaluator selectedEvaluator = null;
        for (User u : userService.getEvaluators()) {
            if (u.getName().equals(selectedEvaluatorName)) {
                selectedEvaluator = (Evaluator) u;
                break;
            }
        }

        if (selectedSession != null && selectedEvaluator != null) {
            sessionService.assignEvaluator(selectedSession.getId(), selectedEvaluator.getId());
            loadAssignmentData();
        }
    }

    private void removeEvaluatorFromSession() {
        int selectedRow = sessionEvaluatorsTable.getSelectedRow();
        if (selectedRow < 0 || sessionSelectCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select an evaluator to remove.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedSessionName = (String) sessionSelectCombo.getSelectedItem();
        Session selectedSession = null;
        for (Session s : sessionService.getAllSessions()) {
            if (s.getSessionName().equals(selectedSessionName)) {
                selectedSession = s;
                break;
            }
        }

        if (selectedSession == null) return;

        List<Evaluator> evaluators = sessionService.getSessionEvaluators(selectedSession.getId());
        if (selectedRow < evaluators.size()) {
            Evaluator eval = evaluators.get(selectedRow);
            sessionService.unassignEvaluator(selectedSession.getId(), eval.getId());
            loadAssignmentData();
        }
    }

    // Award Methods
    private void addVoteToSelected() {
        int selectedRow = submissionsVotesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a submission to add a vote.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Submission> submissions = submissionService.getAllSubmissions();
        if (selectedRow < submissions.size()) {
            Submission sub = submissions.get(selectedRow);
            submissionService.incrementPeoplesChoiceVotes(sub.getId());
            refreshAwardsData();
        }
    }

    private void computeWinners() {
        awardService.computeAllWinners(LocalDate.now().plusMonths(1));
        JOptionPane.showMessageDialog(this, "Winners computed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        generateCeremonyAgenda();
    }

    private void generateCeremonyAgenda() {
        String agenda = awardService.generateCeremonyAgenda(LocalDate.now().plusMonths(1));
        ceremonyAgendaArea.setText(agenda);
    }

    // Report Methods
    private void showScheduleReport() {
        reportArea.setText(reportService.generateScheduleReport());
        reportArea.setCaretPosition(0);
    }

    private void showEvaluationReport() {
        reportArea.setText(reportService.generateEvaluationReport());
        reportArea.setCaretPosition(0);
    }

    private void showStatisticsReport() {
        reportArea.setText(reportService.generateStatisticsReport());
        reportArea.setCaretPosition(0);
    }

    private void showFullReport() {
        reportArea.setText(reportService.generateFullReport());
        reportArea.setCaretPosition(0);
    }

    private void exportReport() {
        if (reportArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please generate a report first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("seminar_report.txt"));
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.endsWith(".txt")) {
                filePath += ".txt";
            }

            if (reportService.exportToText(reportArea.getText(), filePath)) {
                JOptionPane.showMessageDialog(this, "Report exported successfully to:\n" + filePath, "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export report.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshAwardsData() {
        submissionsVotesModel.setRowCount(0);
        for (Submission sub : submissionService.getAllSubmissions()) {
            User student = DataStore.getInstance().getUser(sub.getStudentId());
            String studentName = student != null ? student.getName() : "Unknown";
            double avgScore = evaluationService.calculateAverageScore(sub.getId());

            submissionsVotesModel.addRow(new Object[]{
                    sub.getResearchTitle(),
                    studentName,
                    sub.getPresentationType().getDisplayName(),
                    avgScore > 0 ? String.format("%.2f%%", avgScore) : "N/A",
                    sub.getPeoplesChoiceVotes()
            });
        }
    }

    public void refreshData() {
        // Update dashboard statistics
        studentsCountLabel.setText(String.valueOf(userService.getStudents().size()));
        evaluatorsCountLabel.setText(String.valueOf(userService.getEvaluators().size()));
        sessionsCountLabel.setText(String.valueOf(sessionService.getAllSessions().size()));
        submissionsCountLabel.setText(String.valueOf(submissionService.getAllSubmissions().size()));

        // Refresh sessions table
        sessionsTableModel.setRowCount(0);
        for (Session session : sessionService.getAllSessions()) {
            sessionsTableModel.addRow(new Object[]{
                    session.getSessionName(),
                    session.getDate(),
                    session.getStartTime() + " - " + session.getEndTime(),
                    session.getVenue(),
                    session.getSessionType().getDisplayName(),
                    session.getAssignedSubmissionIds().size(),
                    session.getAssignedEvaluatorIds().size()
            });
        }

        // Refresh session combo
        sessionSelectCombo.removeAllItems();
        for (Session session : sessionService.getAllSessions()) {
            sessionSelectCombo.addItem(session.getSessionName());
        }

        // Refresh evaluator combo
        evaluatorCombo.removeAllItems();
        for (User u : userService.getEvaluators()) {
            evaluatorCombo.addItem(u.getName());
        }

        // Refresh awards data
        refreshAwardsData();

        // Load assignment data if a session is selected
        if (sessionSelectCombo.getItemCount() > 0) {
            sessionSelectCombo.setSelectedIndex(0);
            loadAssignmentData();
        }
    }
}
